package io.github.mortuusars.salt.particle;

import com.mojang.serialization.MapCodec;
import io.github.mortuusars.salt.Salt;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NonNull;

@SuppressWarnings("unused")
// useless lol
public class EatingParticleOptions implements ParticleOptions {
    public static final MapCodec<EatingParticleOptions> CODEC = MapCodec.unit(new EatingParticleOptions());

    public static final StreamCodec<ByteBuf, EatingParticleOptions> STREAM_CODEC = StreamCodec.unit(new EatingParticleOptions());

    public EatingParticleOptions() {}

    @Override
    public @NonNull ParticleType<?> getType() {
        return Salt.ParticleTypes.EATING_SALT.get();
    }
}
