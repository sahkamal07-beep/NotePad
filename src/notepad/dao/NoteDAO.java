package notepad.dao;

import notepad.model.Note;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDAO {

	// Add a new note
	public boolean addNote(int userId, String title, String content) {
		String sql = "INSERT INTO notes (user_id, title, content) VALUES (?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, userId);
			pstmt.setString(2, title);
			pstmt.setString(3, content);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// Get all notes for a user
	public List<Note> getNotesByUser(int userId) {
		List<Note> notes = new ArrayList<>();
		String sql = "SELECT * FROM notes WHERE user_id = ? ORDER BY created_date DESC";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, userId);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Note note = new Note();
				note.setId(rs.getInt("note_id"));
				note.setUserId(rs.getInt("user_id"));
				note.setTitle(rs.getString("title"));
				note.setContent(rs.getString("content"));
				note.setCreatedDate(rs.getTimestamp("created_date"));
				notes.add(note);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return notes;
	}

	// Get a single note by ID
	public Note getNoteById(int noteId) {
		String sql = "SELECT * FROM notes WHERE note_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, noteId);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Note note = new Note();
				note.setId(rs.getInt("note_id"));
				note.setUserId(rs.getInt("user_id"));
				note.setTitle(rs.getString("title"));
				note.setContent(rs.getString("content"));
				note.setCreatedDate(rs.getTimestamp("created_date"));
				return note;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	// Update a note
	public boolean updateNote(int noteId, String title, String content) {
		String sql = "UPDATE notes SET title = ?, content = ? WHERE note_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, title);
			pstmt.setString(2, content);
			pstmt.setInt(3, noteId);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// Delete a note
	public boolean deleteNote(int noteId) {
		String sql = "DELETE FROM notes WHERE note_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, noteId);
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// Search notes by title or content
	public List<Note> searchNotes(int userId, String keyword) {
		List<Note> notes = new ArrayList<>();
		String sql = "SELECT * FROM notes WHERE user_id = ? AND (title LIKE ? OR content LIKE ?) ORDER BY created_date DESC";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, userId);
			pstmt.setString(2, "%" + keyword + "%");
			pstmt.setString(3, "%" + keyword + "%");
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Note note = new Note();
				note.setId(rs.getInt("note_id"));
				note.setTitle(rs.getString("title"));
				note.setContent(rs.getString("content"));
				note.setCreatedDate(rs.getTimestamp("created_date"));
				notes.add(note);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return notes;
	}
}
