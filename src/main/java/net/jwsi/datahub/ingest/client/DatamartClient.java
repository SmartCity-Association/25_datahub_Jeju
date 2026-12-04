package net.jwsi.datahub.ingest.client;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import com.zaxxer.hikari.HikariDataSource;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;

@Component
@RequiredArgsConstructor
public class DatamartClient implements DisposableBean {
    private final DatahubProperties properties;

    private HikariDataSource dataSource;
    private NamedParameterJdbcTemplate jdbc;
    private HikariDataSource writeDataSource;
    private NamedParameterJdbcTemplate writer;
    private HikariDataSource snapshotDataSource;
    private NamedParameterJdbcTemplate snapshots;

    public boolean chargerSyncEnabled() {
        return connectable() && !Texts.isBlank(properties.getDatamart().getChargerQuery());
    }

    public List<Map<String, Object>> chargerStatuses(List<String> statIds) {
        return query(properties.getDatamart().getChargerQuery(), new MapSqlParameterSource("statIds", statIds));
    }

    public boolean chargerInfoSyncEnabled() {
        return connectable() && !Texts.isBlank(properties.getDatamart().getChargerInfoQuery());
    }

    public List<Map<String, Object>> chargerInfos(List<String> statIds) {
        return query(properties.getDatamart().getChargerInfoQuery(), new MapSqlParameterSource("statIds", statIds));
    }

    public boolean usable(String query) {
        return connectable() && !Texts.isBlank(query);
    }

    public List<Map<String, Object>> parking(String query, List<String> prkMngIds) {
        return query(query, new MapSqlParameterSource("prkMngIds", prkMngIds));
    }

    public String eventQuery(SensorKind kind) {
        DatahubProperties.Datamart cfg = properties.getDatamart();
        String query = switch (kind) {
            case VIDEO -> cfg.getVideoEventQuery();
            case SOUND -> cfg.getSoundEventQuery();
            case CO2 -> cfg.getCo2EventQuery();
        };
        return connectable() && !Texts.isBlank(query) ? query : null;
    }

    public List<Map<String, Object>> events(String query, LocalDateTime fromDt) {
        return query(query, new MapSqlParameterSource("fromDt", Timestamp.valueOf(fromDt)));
    }

    public boolean snapshotEnabled() {
        return connectable() && !Texts.isBlank(properties.getDatamart().getSnapshotQuery());
    }

    public String snapshot(String dvcMngNo, LocalDateTime ocrnDt) {
        MapSqlParameterSource params = new MapSqlParameterSource("dvcMngNo", dvcMngNo)
                .addValue("ocrnDt", Timestamp.valueOf(ocrnDt));
        return snapshots().query(properties.getDatamart().getSnapshotQuery(), params,
                (ResultSetExtractor<String>) rs -> rs.next() ? rs.getString(1) : null);
    }

    public boolean incidentPushEnabled() {
        return connectable() && !Texts.isBlank(properties.getDatamart().getIncidentInsert());
    }

    public boolean incidentRecoveryEnabled() {
        return incidentPushEnabled() && !Texts.isBlank(properties.getDatamart().getIncidentExists());
    }

    public List<String> existingIncidents(List<Long> fnlevtNos) {
        return jdbc().queryForList(properties.getDatamart().getIncidentExists(),
                new MapSqlParameterSource("fnlevtNos", fnlevtNos), String.class);
    }

    public int insertIncident(Map<String, Object> params) {
        return writer().update(properties.getDatamart().getIncidentInsert(), new MapSqlParameterSource(params));
    }

    private List<Map<String, Object>> query(String sql, MapSqlParameterSource params) {
        return jdbc().queryForList(sql, params);
    }

    private boolean connectable() {
        DatahubProperties.Datamart cfg = properties.getDatamart();
        return cfg.isEnabled() && !Texts.isBlank(cfg.getUrl());
    }

    private synchronized NamedParameterJdbcTemplate jdbc() {
        if (jdbc == null) {
            dataSource = pool("datamart", 2, true, 10000);
            jdbc = template(dataSource, 30);
        }
        return jdbc;
    }

    private synchronized NamedParameterJdbcTemplate writer() {
        if (writer == null) {
            writeDataSource = pool("datamart-write", 1, false, 10000);
            writer = template(writeDataSource, 30);
        }
        return writer;
    }

    private synchronized NamedParameterJdbcTemplate snapshots() {
        if (snapshots == null) {
            snapshotDataSource = pool("datamart-snapshot", 1, true, 3000);
            snapshots = template(snapshotDataSource, 5);
            snapshots.getJdbcTemplate().setMaxRows(1);
        }
        return snapshots;
    }

    private HikariDataSource pool(String name, int size, boolean readOnly, long connectionTimeoutMs) {
        DatahubProperties.Datamart cfg = properties.getDatamart();
        HikariDataSource ds = new HikariDataSource();
        ds.setPoolName(name);
        ds.setJdbcUrl(cfg.getUrl());
        ds.setUsername(cfg.getUsername());
        ds.setPassword(cfg.getPassword());
        ds.setMaximumPoolSize(size);
        ds.setMinimumIdle(0);
        ds.setReadOnly(readOnly);
        ds.setConnectionTimeout(connectionTimeoutMs);
        ds.addDataSourceProperty("socketTimeout", "60");
        ds.addDataSourceProperty("tcpKeepAlive", "true");
        return ds;
    }

    private static NamedParameterJdbcTemplate template(HikariDataSource ds, int queryTimeoutSec) {
        NamedParameterJdbcTemplate t = new NamedParameterJdbcTemplate(ds);
        t.getJdbcTemplate().setQueryTimeout(queryTimeoutSec);
        return t;
    }

    @Override
    public void destroy() {
        if (dataSource != null) {
            dataSource.close();
        }
        if (writeDataSource != null) {
            writeDataSource.close();
        }
        if (snapshotDataSource != null) {
            snapshotDataSource.close();
        }
    }
}
