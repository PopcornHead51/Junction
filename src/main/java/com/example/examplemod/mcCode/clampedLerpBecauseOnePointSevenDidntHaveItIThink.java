package com.example.examplemod.mcCode;

public class clampedLerpBecauseOnePointSevenDidntHaveItIThink {

    public static double clampedLerp(double lowerBnd, double upperBnd, double slide)
    {
        if (slide < 0.0D)
        {
            return lowerBnd;
        }
        else
        {
            return slide > 1.0D ? upperBnd : lowerBnd + (upperBnd - lowerBnd) * slide;
        }
    }

}
