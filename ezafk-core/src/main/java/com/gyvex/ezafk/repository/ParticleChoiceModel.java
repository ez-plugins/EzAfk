package com.gyvex.ezafk.repository;

import com.github.ezframework.jaloquent.model.Model;
import com.github.ezframework.jaloquent.model.ModelFactory;

/**
 * Persisted per-player AFK particle selection (id = player UUID, effect = particles.yml effect id).
 */
public final class ParticleChoiceModel extends Model {

    public static final String TABLE_PREFIX = "afk_particles";

    public static final ModelFactory<ParticleChoiceModel> FACTORY = (id, data) -> {
        ParticleChoiceModel m = new ParticleChoiceModel(id);
        m.fromMap(data);
        return m;
    };

    public ParticleChoiceModel(String id) {
        super(id);
        setFillable("effect");
    }

    public String getEffect() {
        return getAs("effect", String.class, "");
    }

    public void setEffect(String effect) {
        set("effect", effect);
    }
}
