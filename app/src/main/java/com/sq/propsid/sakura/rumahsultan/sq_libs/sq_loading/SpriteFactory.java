package com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading;

import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.sprite.Sprite;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.ChasingDots;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.Circle;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.CubeGrid;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.DoubleBounce;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.FadingCircle;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.FoldingCube;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.MultiplePulse;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.MultiplePulseRing;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.Pulse;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.PulseRing;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.RotatingCircle;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.RotatingPlane;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.ThreeBounce;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.WanderingCubes;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_loading.style.Wave;

/**
 * Created by ybq.
 */
public class SpriteFactory {

    public static Sprite create(Style style) {
        Sprite sprite = null;
        switch (style) {
            case ROTATING_PLANE:
                sprite = new RotatingPlane();
                break;
            case DOUBLE_BOUNCE:
                sprite = new DoubleBounce();
                break;
            case WAVE:
                sprite = new Wave();
                break;
            case WANDERING_CUBES:
                sprite = new WanderingCubes();
                break;
            case PULSE:
                sprite = new Pulse();
                break;
            case CHASING_DOTS:
                sprite = new ChasingDots();
                break;
            case THREE_BOUNCE:
                sprite = new ThreeBounce();
                break;
            case CIRCLE:
                sprite = new Circle();
                break;
            case CUBE_GRID:
                sprite = new CubeGrid();
                break;
            case FADING_CIRCLE:
                sprite = new FadingCircle();
                break;
            case FOLDING_CUBE:
                sprite = new FoldingCube();
                break;
            case ROTATING_CIRCLE:
                sprite = new RotatingCircle();
                break;
            case MULTIPLE_PULSE:
                sprite = new MultiplePulse();
                break;
            case PULSE_RING:
                sprite = new PulseRing();
                break;
            case MULTIPLE_PULSE_RING:
                sprite = new MultiplePulseRing();
                break;
            default:
                break;
        }
        return sprite;
    }
}
