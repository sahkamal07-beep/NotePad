package notepad.model;

import java.sql.Timestamp;

public class Note {
	private int id;
	private int userId;
	private String title;
	private String content;
	private Timestamp createdDate;

	// Constructors
	public Note() {
	}

	public Note(int id, int userId, String title, String content, Timestamp createdDate) {
		this.id = id;
		this.userId = userId;
		this.title = title;
		this.content = content;
		this.createdDate = createdDate;
	}

	// Getters and Setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Timestamp getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Timestamp createdDate) {
		this.createdDate = createdDate;
	}
}