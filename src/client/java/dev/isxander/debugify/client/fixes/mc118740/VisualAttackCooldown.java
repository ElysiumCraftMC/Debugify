package dev.isxander.debugify.client.fixes.mc118740;


/**
 * Taken from <a href="https://github.com/Moulberry/MoulberrysTweaks">MoulberrysTweaks</a>
 * under MIT license
 *
 * @author Moulberry
 */
public interface VisualAttackCooldown {
    float debugify$getVisualAttackCooldownProgress(float baseTime);

    void debugify$resetVisualAttackCooldown();

    void debugify$tickVisualAttackCooldown();
}
