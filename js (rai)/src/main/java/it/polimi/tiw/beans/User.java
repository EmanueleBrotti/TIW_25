package it.polimi.tiw.beans;

public class User {
	private int id;
	private String username;
	private String name;
	private String surname;
	private String address;
	
	public User() {}
	public User(User u) {
		this.id = u.getId();
		this.username = u.getUsername();
		this.name = u.getName();
		this.surname = u.getSurname();
		this.address = u.getAddress();
	}
	
	public void setId(int id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSurname() {
		return surname;
	}

	public void setSurname(String surname) {
		this.surname = surname;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public int getId() {
		return id;
	}
	
	
}
