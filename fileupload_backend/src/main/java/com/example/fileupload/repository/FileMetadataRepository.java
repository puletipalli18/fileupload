package com.example.fileupload.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class FileMetadataRepository {

	private static final RowMapper<StoredFile> ROW_MAPPER = FileMetadataRepository::mapRow;

	private final JdbcTemplate jdbcTemplate;

	public FileMetadataRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void save(StoredFile file) {
		jdbcTemplate.update(
				"INSERT INTO uploaded_file (id, filename, content_type, size, uploaded_at) VALUES (?, ?, ?, ?, ?)",
				file.id().toString(),
				file.filename(),
				file.contentType(),
				file.size(),
				file.uploadedAt().atOffset(ZoneOffset.UTC));
	}

	public List<StoredFile> findAll() {
		return jdbcTemplate.query(
				"SELECT id, filename, content_type, size, uploaded_at FROM uploaded_file ORDER BY uploaded_at DESC, id",
				ROW_MAPPER);
	}

	public Optional<StoredFile> findById(UUID id) {
		return jdbcTemplate.query(
						"SELECT id, filename, content_type, size, uploaded_at FROM uploaded_file WHERE id = ?",
						ROW_MAPPER,
						id.toString())
				.stream()
				.findFirst();
	}

	public void deleteById(UUID id) {
		jdbcTemplate.update("DELETE FROM uploaded_file WHERE id = ?", id.toString());
	}

	private static StoredFile mapRow(ResultSet resultSet, int rowNumber) throws SQLException {
		OffsetDateTime uploadedAt = resultSet.getObject("uploaded_at", OffsetDateTime.class);
		Instant uploadedAtInstant = uploadedAt == null
				? resultSet.getTimestamp("uploaded_at").toInstant()
				: uploadedAt.toInstant();
		return new StoredFile(
				UUID.fromString(resultSet.getString("id")),
				resultSet.getString("filename"),
				resultSet.getString("content_type"),
				resultSet.getLong("size"),
				uploadedAtInstant);
	}
}
