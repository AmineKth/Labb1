package com.example.webshop.util;

import com.example.webshop.error.WebshopException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Db {

    /** Delad JNDI-datakälla som används i hela applikationen. */
    private static DataSource ds;


    public static Connection get() {
        try {
            if (ds == null) {
                try {
                    Context init = new InitialContext();
                    Context env = (Context) init.lookup("java:/comp/env");
                    ds = (DataSource) env.lookup("jdbc/WebshopDS");
                } catch (NamingException e) {
                    throw new WebshopException.DataAccess("JNDI-datakälla hittades inte: jdbc/WebshopDS", e);
                }
            }
            return ds.getConnection();
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte öppna databasanslutning.", e);
        }
    }
}
