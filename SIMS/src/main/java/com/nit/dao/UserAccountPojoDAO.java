package com.nit.dao;

import java.io.InputStream;
import java.io.IOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.Properties;

import com.nit.pojo.UserAccountPojo;

public class UserAccountPojoDAO {

	private Connection connection;

	private PreparedStatement insertPstmt;
	private PreparedStatement loginPstmt;
	private PreparedStatement selectPstmt;
	private PreparedStatement updatePstmt;
	private PreparedStatement deletePstmt;

	public boolean openConnection() {

		try {
			Properties props = new Properties();

			InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("driverinfo.properties");

			props.load(inputStream);

			String dbDriver = props.getProperty("DB_DRIVER");
			String dbURL = props.getProperty("DB_URL");
			String dbUSN = props.getProperty("DB_USN");
			String dbPWD = props.getProperty("DB_PWD");

			Class.forName(dbDriver);
			connection = DriverManager.getConnection(dbURL, dbUSN, dbPWD);

			return true;

		} catch (IOException | ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}

		return false;

	}// openConnection() end

	public void closeConnection() {
		try {
			if (connection != null)
				connection.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}// closeConnection() end

	public boolean createPreparedStatements() {
		try {
			StringBuilder insertQueryBuilder = new StringBuilder();
			insertQueryBuilder.append("INSERT INTO user_account(user_id, username, password, email, mobile)\n");
			insertQueryBuilder.append("values(?, ?, ?, ?, ?)");
			insertPstmt = connection.prepareStatement(insertQueryBuilder.toString());

			StringBuilder loginQueryBuilder = new StringBuilder();
			loginQueryBuilder.append("SELECT user_id FROM user_account\n");
			loginQueryBuilder.append("WHERE username=?\n");
			loginQueryBuilder.append("AND password=?\n");
			loginPstmt = connection.prepareStatement(loginQueryBuilder.toString());

			StringBuilder selectQueryBuilder = new StringBuilder();
			selectQueryBuilder.append("SELECT user_id, username, password, email, mobile\n");
			selectQueryBuilder.append("FROM user_account\n");
			selectQueryBuilder.append("WHERE user_id=?\n");
			selectPstmt = connection.prepareStatement(selectQueryBuilder.toString());

			StringBuilder updateQueryBuilder = new StringBuilder();
			updateQueryBuilder.append("UPDATE user_account\n");
			updateQueryBuilder.append("SET password=?, email=?, mobile=?\n");
			updateQueryBuilder.append("WHERE user_id=?\n");
			updatePstmt = connection.prepareStatement(updateQueryBuilder.toString());

			StringBuilder deleteQueryBuilder = new StringBuilder();
			deleteQueryBuilder.append("DELETE FROM user_account\n");
			deleteQueryBuilder.append("WHERE user_id=?\n");
			deletePstmt = connection.prepareStatement(deleteQueryBuilder.toString());

			return true;

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;

	}// createPS() close

	public void closePreparedStements() {
		try {
			if (insertPstmt != null)
				insertPstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try {
			if (loginPstmt != null)
				loginPstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try {
			if (selectPstmt != null)
				selectPstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try {
			if (updatePstmt != null)
				updatePstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try {
			if (deletePstmt != null)
				deletePstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}// closePstmt() end

	public boolean create(UserAccountPojo account) {

		try {
			insertPstmt.setLong(1, account.getUserId());
			insertPstmt.setString(2, account.getUsername());
			insertPstmt.setString(3, account.getPassword());
			insertPstmt.setString(4, account.getEmail());
			insertPstmt.setLong(5, account.getMobile());

			insertPstmt.executeUpdate();
			return true;

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	public long login(String username, String password) {
		try {
			loginPstmt.setString(1, username);
			loginPstmt.setString(2, password);

			ResultSet rs = loginPstmt.executeQuery();
			if (rs.next())
				return rs.getLong(1);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}

	public UserAccountPojo getAccount(long userid) {

		try {
			selectPstmt.setLong(1, userid);

			try (ResultSet rs = selectPstmt.executeQuery()) {

				UserAccountPojo account = new UserAccountPojo();
				if (rs.next()) {
					account.setUserId(rs.getLong(1));
					account.setUsername(rs.getString(2));
					account.setPassword(rs.getString(3));
					account.setEmail(rs.getString(4));
					account.setMobile(rs.getLong(5));

					return account;
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public ArrayList<UserAccountPojo> getAccounts() {

		try (Statement stmt = connection.createStatement();
				ResultSet rs = stmt.executeQuery("SELECT * FROM user_account order by user_id");) {
			ArrayList<UserAccountPojo> accountsList = new ArrayList<>();

			while (rs.next()) {
				UserAccountPojo account = new UserAccountPojo();

				account.setUserId(rs.getLong(1));
				account.setUsername(rs.getString(2));
				account.setPassword(rs.getString(3));
				account.setEmail(rs.getString(4));
				account.setMobile(rs.getLong(5));

				accountsList.add(account);
			}

			return accountsList;

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public UserAccountPojo update(long userId) {

		return getAccount(userId);
	}

	public boolean save(UserAccountPojo account) {
		try {
			updatePstmt.setString(1, account.getPassword()); // for updating
			updatePstmt.setString(2, account.getEmail()); // for updating
			updatePstmt.setLong(3, account.getMobile()); // for updating
			updatePstmt.setLong(4, account.getUserId()); // for where condition

			int updatedCount = updatePstmt.executeUpdate();

			if (updatedCount == 1)
				return true;

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public boolean delete(long userId) {
		try {
			deletePstmt.setLong(1, userId);
			int deletedRows = deletePstmt.executeUpdate();

			if (deletedRows == 1)
				return true;

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
}
