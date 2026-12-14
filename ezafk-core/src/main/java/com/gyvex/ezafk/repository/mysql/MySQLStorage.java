package com.gyvex.ezafk.repository.mysql;

import com.github.ezframework.jaloquent.config.DatabaseSettings;
import com.github.ezframework.jaloquent.config.JdbcScheme;
import com.github.ezframework.jaloquent.config.JaloquentConfig;
import com.github.ezframework.jaloquent.migration.Migration;
import com.github.ezframework.jaloquent.migration.MigrationRunner;
import com.github.ezframework.jaloquent.migration.Schema;
import com.github.ezframework.jaloquent.model.Model;
import com.github.ezframework.jaloquent.model.ModelRepository;
import com.github.ezframework.jaloquent.model.TableRegistry;
import com.github.ezframework.jaloquent.store.sql.DataSourceJdbcStore;
import com.github.ezframework.javaquerybuilder.query.sql.SqlDialect;
import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.repository.AfkTimeModel;
import com.gyvex.ezafk.repository.ParticleChoiceModel;
import com.gyvex.ezafk.repository.StorageRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * MySQL storage backend using Jaloquent's ModelRepository with a
 * DataSourceJdbcStore backed by a DriverManager JDBC connection.
 */
public class MySQLStorage implements StorageRepository {

    private static final Map<String, String> TABLE_COLUMNS = Map.of(
            "id",      "VARCHAR(36) PRIMARY KEY",
            "seconds", "BIGINT NOT NULL DEFAULT 0"
    );

    private static final Map<String, String> PARTICLE_COLUMNS = Map.of(
            "id",     "VARCHAR(36) PRIMARY KEY",
            "effect", "VARCHAR(64) NOT NULL DEFAULT ''"
    );

    private DataSourceJdbcStore store;
    private ModelRepository<AfkTimeModel> repo;
    private ModelRepository<ParticleChoiceModel> particleRepo;

    @Override
    public void init() throws Exception {
        try {
            org.bukkit.configuration.file.FileConfiguration cfg =
                    Registry.get().getConfigManager().getMysqlConfig();
            String host     = cfg.getString("host", "localhost");
            int    port     = cfg.getInt("port", 3306);
            String db       = cfg.getString("database", "ezafk");
            String user     = cfg.getString("username", "root");
            String pass     = cfg.getString("password", "");

            DatabaseSettings settings = DatabaseSettings.builder()
                    .jdbcScheme(JdbcScheme.MYSQL)
                    .host(host)
                    .port(port)
                    .databaseName(db)
                    .username(user)
                    .password(pass)
                    .build();
            JaloquentConfig.setDatabaseSettings(settings);
            store = JaloquentConfig.buildStore();

            new MigrationRunner(store, SqlDialect.MYSQL, List.of(new CreateAfkTimesTable(), new CreateAfkParticlesTable()))
                    .run();

            TableRegistry.register(AfkTimeModel.TABLE_PREFIX, "afk_times", TABLE_COLUMNS);
            repo = new ModelRepository<>(store, AfkTimeModel.TABLE_PREFIX, AfkTimeModel.FACTORY,
                    SqlDialect.MYSQL);
        TableRegistry.register(ParticleChoiceModel.TABLE_PREFIX, "afk_particles", PARTICLE_COLUMNS);
        particleRepo = new ModelRepository<>(store, ParticleChoiceModel.TABLE_PREFIX, ParticleChoiceModel.FACTORY,
                SqlDialect.MYSQL);
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQLStorage init failed: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public Map<UUID, Long> loadAll() {
        final Map<UUID, Long> result = new java.util.HashMap<>();
        try {
            for (final AfkTimeModel m : repo.query(Model.queryBuilder().build())) {
                try {
                    result.put(UUID.fromString(m.getId()), m.getSeconds());
                } catch (IllegalArgumentException ignored) {}
            }
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL loadAll failed: " + e.getMessage());
        }
        return result;
    }

    @Override
    public void savePlayerAfkTime(UUID player, long seconds) {
        if (player == null || store == null) return;
        final AfkTimeModel model = new AfkTimeModel(player.toString());
        model.setSeconds(seconds);
        try {
            repo.save(model);
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL save failed: " + e.getMessage());
        }
    }

    @Override
    public long getPlayerAfkTime(UUID player) {
        if (player == null || store == null) return 0L;
        try {
            return repo.find(player.toString())
                    .map(AfkTimeModel::getSeconds)
                    .orElse(0L);
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL read failed: " + e.getMessage());
            return 0L;
        }
    }

    @Override
    public void deletePlayer(UUID player) {
        if (player == null || store == null) return;
        try {
            repo.delete(player.toString());
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL delete failed: " + e.getMessage());
        }
    }

    @Override
    public String getPlayerParticle(UUID player) {
        if (player == null || store == null || particleRepo == null) return null;
        try {
            return particleRepo.find(player.toString())
                    .map(ParticleChoiceModel::getEffect)
                    .filter(effect -> !effect.isEmpty())
                    .orElse(null);
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL particle read failed: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void savePlayerParticle(UUID player, String effectId) {
        if (player == null || effectId == null || store == null || particleRepo == null) return;
        final ParticleChoiceModel model = new ParticleChoiceModel(player.toString());
        model.setEffect(effectId);
        try {
            particleRepo.save(model);
        } catch (Exception e) {
            Registry.get().getLogger().warning("MySQL particle save failed: " + e.getMessage());
        }
    }

    @Override
    public void saveAll() {
        // Writes are immediate via repo.save(); nothing to flush.
    }

    @Override
    public void shutdown() {
        // DataSourceJdbcStore closes connections on its own; no explicit shutdown needed.
    }

    // =========================================================================
    // Inner migration class
    // =========================================================================

    private static final class CreateAfkTimesTable implements Migration {
        @Override
        public String getId() { return "2026_04_23_001_create_afk_times"; }

        @Override
        public void up(Schema schema) throws com.github.ezframework.jaloquent.exception.MigrationException {
            schema.create("afk_times", t -> t
                    .column("id", "VARCHAR(36) NOT NULL")
                    .primaryKey("id")
                    .column("seconds", "BIGINT NOT NULL DEFAULT 0")
                    .ifNotExists()
            );
        }

        @Override
        public void down(Schema schema) throws com.github.ezframework.jaloquent.exception.MigrationException {
            schema.dropIfExists("afk_times");
        }
    }

    private static final class CreateAfkParticlesTable implements Migration {
        @Override
        public String getId() { return "2026_12_14_001_create_afk_particles"; }

        @Override
        public void up(Schema schema) throws com.github.ezframework.jaloquent.exception.MigrationException {
            schema.create("afk_particles", t -> t
                    .column("id", "VARCHAR(36) NOT NULL")
                    .primaryKey("id")
                    .column("effect", "VARCHAR(64) NOT NULL DEFAULT ''")
                    .ifNotExists()
            );
        }

        @Override
        public void down(Schema schema) throws com.github.ezframework.jaloquent.exception.MigrationException {
            schema.dropIfExists("afk_particles");
        }
    }
}
