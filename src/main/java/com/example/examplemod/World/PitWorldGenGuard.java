package com.example.examplemod.World;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Stops runaway world generation in the Pit.
 *
 * A generator that reaches into chunks that do not exist yet forces those to be generated, which runs every
 * generator again there. With a long enough reach this never ends, and the server hangs. This watches which
 * generator of which mod asks for the extra chunks. One that asks for too many at once is switched off in the
 * Pit, and only there, until the game restarts.
 *
 * Generatormods (Great Walls, Walled Cities, CA Ruins) is meant to build in the Pit and does need many chunks: a
 * wall is up to 1000 blocks long. What makes it run away is that every chunk loaded for one wall may start
 * another structure, and on the flat Pit nothing stops a wall early. It is therefore not limited in size, but never
 * starts a structure in a chunk that is only there for another structure.
 */
public class PitWorldGenGuard {

    private static final int DIMENSION = ExampleMod.dimensionIDPit;
    /** Normal generation touches direct neighbours. Anything this far from the chunk being populated is not. */
    private static final int FAR = 3;
    private static final int MAX_TRACES = 5;
    /** Package of all three Generatormods generators. */
    private static final String STRUCTURE_PLANNERS = "assets.generator.";
    private static final Logger LOG = LogManager.getLogger("Junction");

    private static int limit = 8;
    private static boolean registered;

    /** What is being populated right now, innermost last. Only used on the server thread. */
    private static final List<Task> running = new ArrayList<Task>();
    private static final Set<String> traced = new HashSet<String>();
    /** Whether Generatormods is building, and the chunks that were loaded since it started. */
    private static boolean planning;
    private static final List<Chunk> plannedChunks = new ArrayList<Chunk>();

    private static class Task {

        final int chunkX, chunkZ;
        /** Whether this is Generatormods at work, which may reach far. */
        boolean planner;
        /** Chunks that this step itself asked for, without what those went on to load. */
        int loaded;

        Task(int chunkX, int chunkZ) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
        }
    }

    public static void loadConfig(Configuration config) {
        limit = config.getInt("maxExtraChunksPerGenerator", "pit", 8, -1, 1024,
                "Switch off another mod's world generator in the Pit once it forces more than this many extra "
                        + "chunks to generate in one go. 0 keeps all other mods' generators out of the Pit. "
                        + "Generatormods is always allowed, but builds one structure at a time. "
                        + "-1 turns this protection off.");
        if (config.hasChanged()) config.save();
    }

    /** Call whenever a server is about to start, when all generators are known. */
    @SuppressWarnings("unchecked")
    public static void install() {
        reset();
        if (limit < 0) return;
        try {
            Field sorted = GameRegistry.class.getDeclaredField("sortedGeneratorList");
            sorted.setAccessible(true);
            if (sorted.get(null) == null) {
                Method compute = GameRegistry.class.getDeclaredMethod("computeSortedGeneratorList");
                compute.setAccessible(true);
                compute.invoke(null);
            }
            List<IWorldGenerator> guarded = new ArrayList<IWorldGenerator>();
            for (IWorldGenerator generator : (List<IWorldGenerator>) sorted.get(null)) {
                boolean ours = generator instanceof Guarded || generator.getClass().getName().startsWith("com.example.examplemod.");
                guarded.add(ours ? generator : new Guarded(generator));
            }
            sorted.set(null, guarded);
        } catch (ReflectiveOperationException e) {
            LOG.error("Could not protect the Pit from runaway world generation", e);
            return;
        }
        if (registered) return;
        registered = true;
        PitWorldGenGuard events = new PitWorldGenGuard();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    private static void reset() {
        running.clear();
        plannedChunks.clear();
        planning = false;
    }

    /** Passes everything on to the real generator, but keeps count in the Pit. */
    private static class Guarded implements IWorldGenerator {

        private final IWorldGenerator generator;
        private final boolean planner;
        private boolean blocked;

        Guarded(IWorldGenerator generator) {
            this.generator = generator;
            this.planner = generator.getClass().getName().startsWith(STRUCTURE_PLANNERS);
        }

        @Override
        public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
                             IChunkProvider chunkProvider) {
            if (world.isRemote || world.provider.dimensionId != DIMENSION) {
                generator.generate(random, chunkX, chunkZ, world, chunkGenerator, chunkProvider);
                return;
            }
            if (planner ? planning : blocked || limit == 0) return;
            int depth = running.size();
            Task task = new Task(chunkX, chunkZ);
            task.planner = planner;
            running.add(task);
            if (planner) planning = true;
            try {
                generator.generate(random, chunkX, chunkZ, world, chunkGenerator, chunkProvider);
            } finally {
                while (running.size() > depth) running.remove(running.size() - 1);
                if (planner) {
                    planning = false;
                    release(world);
                }
            }
            if (!planner && task.loaded > limit && !blocked) {
                blocked = true;
                LOG.warn("World generator " + generator.getClass().getName() + " forced " + task.loaded
                        + " extra chunks to generate from chunk " + chunkX + ", " + chunkZ
                        + ". It is now switched off in the Pit. You can also exclude dimension " + DIMENSION
                        + " in that mod's config.");
            }
        }
    }

    /**
     * Nobody watches the far parts of a new structure, so nothing would ever unload them while a player is in the
     * Pit. They are saved, and load again when someone gets there.
     */
    private static void release(World world) {
        if (world instanceof WorldServer) {
            int view = MinecraftServer.getServer().getConfigurationManager().getViewDistance() + 2;
            for (Chunk chunk : plannedChunks) {
                boolean near = false;
                for (Object o : world.playerEntities) {
                    EntityPlayer player = (EntityPlayer) o;
                    near |= Math.abs(MathHelper.floor_double(player.posX / 16.0D) - chunk.xPosition) <= view
                            && Math.abs(MathHelper.floor_double(player.posZ / 16.0D) - chunk.zPosition) <= view;
                }
                if (!near) {
                    ((WorldServer) world).theChunkProviderServer
                            .unloadChunksIfNotNearSpawn(chunk.xPosition, chunk.zPosition);
                }
            }
        }
        plannedChunks.clear();
    }

    // Some mods generate from these events instead, where they cannot be switched off. Those are only reported.

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPopulateStart(PopulateChunkEvent.Pre event) {
        if (event.world.provider.dimensionId == DIMENSION) running.add(new Task(event.chunkX, event.chunkZ));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPopulateEnd(PopulateChunkEvent.Post event) {
        if (event.world.provider.dimensionId == DIMENSION && !running.isEmpty()) running.remove(running.size() - 1);
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (running.isEmpty() || event.world.isRemote || event.world.provider.dimensionId != DIMENSION) return;
        Task task = running.get(running.size() - 1);
        task.loaded++;
        if (planning) plannedChunks.add(event.getChunk());
        if (task.planner) return;
        int dx = Math.abs(event.getChunk().xPosition - task.chunkX), dz = Math.abs(event.getChunk().zPosition - task.chunkZ);
        if (Math.max(dx, dz) < FAR || traced.size() >= MAX_TRACES) return;
        Exception trace = new Exception("Not an error, this shows which mod asked for the chunk");
        if (traced.add(culprit(trace.getStackTrace()))) {
            LOG.warn("Chunk " + event.getChunk().xPosition + ", " + event.getChunk().zPosition + " of the Pit was "
                    + "forced to generate while populating distant chunk " + task.chunkX + ", " + task.chunkZ, trace);
        }
    }

    /** The first class in the trace that belongs to a mod, to report every mod only once. */
    private static String culprit(StackTraceElement[] trace) {
        for (StackTraceElement element : trace) {
            String name = element.getClassName();
            if (name.startsWith("java") || name.startsWith("jdk.") || name.startsWith("sun.")
                    || name.startsWith("net.minecraft") || name.startsWith("cpw.mods.fml")
                    || name.startsWith(PitWorldGenGuard.class.getName())) continue;
            return name;
        }
        return "vanilla";
    }

    /** Nothing is being populated between ticks. Cleans up after a generator that crashed. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) reset();
    }
}
