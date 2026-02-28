package com.nit.listener;

import com.nit.dao.UserAccountPojoDAO;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class HttpSessionListenerHandler implements HttpSessionListener {

	@Override
	public void sessionCreated(HttpSessionEvent se) {

		// Creating UseAccountDAO object
		UserAccountPojoDAO accountDAO = new UserAccountPojoDAO();

		// opening DB connection
		accountDAO.openConnection();

		// creating PreparedStatements
		accountDAO.createPreparedStatements();

		// adding accountDao object to session as attribute
		se.getSession().setAttribute("accountDAO", accountDAO);

		System.out.println("AccountDAO object is stored in session: " + se.getSession());

	}

	public void sessionDestroyed(HttpSessionEvent se) {
		UserAccountPojoDAO accountDAO = (UserAccountPojoDAO) se.getSession().getAttribute("accountDAO");
		accountDAO.closePreparedStements();
		accountDAO.closeConnection();
		accountDAO = null;
		System.out.println("AccountDAO object is unreferenced and destored from session: " + se.getSession());
	}

}
