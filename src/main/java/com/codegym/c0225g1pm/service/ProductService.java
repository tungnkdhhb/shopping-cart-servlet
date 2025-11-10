package com.codegym.c0225g1pm.service;

import com.codegym.c0225g1pm.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductService implements IGeneralService<Product>{
    private static final String SELECT_ALL_PRODUCTS = "select * from product";
    private static final String INSERT_PRODUCT_SQL = "INSERT INTO product (Name, Price, Image ) VALUES (?, ?, ?);";
    private static final String SELECT_PRODUCT_BY_ID = "select * from product where id = ?";
    private static final String UPDATE_PRODUCT_SQL = "update product set name = ?,price= ?, image= ? where id = ?;";
    @Override
    public List<Product> findAll() {
        List<Product> products = new ArrayList<Product>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_PRODUCTS);) {
            ResultSet rs = preparedStatement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                String image = rs.getString("image");
                products.add(new Product(id, name, price, image));
            }
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return products;
    }

    @Override
    public List<Product> findAllWithStoreProcedure() {
        List<Product> products = new ArrayList<Product>();
        String query = "{CALL sp_get_products()}";

        try (Connection connection = DBConnection.getConnection();
             CallableStatement callableStatement = connection.prepareCall(query)) {
            ResultSet rs = callableStatement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                String image = rs.getString("image");
                products.add(new Product(id, name, price, image));
            }
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return products;
    }

    @Override
    public void save(Product product) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_PRODUCT_SQL)) {
            preparedStatement.setString(1, product.getName());
            preparedStatement.setDouble(2, product.getPrice());
            preparedStatement.setString(3, product.getImage());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
    }

    @Override
    public void saveWithStoreProcedure(Product product) throws SQLException {
        String query = "{CALL sp_insert_product(?,?,?)}";
        try (Connection connection = DBConnection.getConnection();
             CallableStatement callableStatement = connection.prepareCall(query);) {
            callableStatement.setString(1, product.getName());
            callableStatement.setDouble(2, product.getPrice());
            callableStatement.setString(3, product.getImage());
            callableStatement.executeUpdate();
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
    }

    @Override
    public Product findById(int id) {
        Product product = null;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_PRODUCT_BY_ID);) {
            preparedStatement.setInt(1, id);
            ResultSet rs = preparedStatement.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                double price = Double.parseDouble(rs.getString("price"));
                String image = rs.getString("image");
                product = new Product(id, name, price, image);
            }
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return product;
    }

    @Override
    public boolean update(Product product) throws SQLException {
        boolean rowUpdated = false;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PRODUCT_SQL);) {
            statement.setString(1, product.getName());
            statement.setDouble(2, product.getPrice());
            statement.setString(3, product.getImage());
            statement.setInt(4, product.getId());
            rowUpdated = statement.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return rowUpdated;
    }

    @Override
    public Product findByIdWithStoreProcedure(int id) {
        String query = "{CALL sp_find_product_by_id(?)}";
        Product product = null;
        try (Connection connection = DBConnection.getConnection();
             CallableStatement callableStatement = connection.prepareCall(query);) {
            callableStatement.setInt(1, id);
            ResultSet rs = callableStatement.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                double price = Double.parseDouble(rs.getString("price"));
                String image = rs.getString("image");
                product = new Product(id, name, price,image);
            }
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return product;
    }

    @Override
    public boolean updateWithStoreProcedure(Product product) throws SQLException {
        String query = "{CALL sp_update_product(?,?,?,?)}";
        boolean rowUpdated;
        try (Connection connection = DBConnection.getConnection();
             CallableStatement statement = connection.prepareCall(query);) {
            statement.setInt(1, product.getId());
            statement.setString(2, product.getName());
            statement.setDouble(3, product.getPrice());
            statement.setString(4, product.getImage());
            rowUpdated = statement.executeUpdate() > 0;
        }
        return rowUpdated;
    }

    public List<Product> findByNameOrPrice(String _name, double _priceFrom, double _priceTo) {
        String query = "{CALL sp_find_product_by_name_and_price(?,?,?)}";
        List<Product> products = new ArrayList<Product>();
        try (Connection connection = DBConnection.getConnection();
             CallableStatement callableStatement = connection.prepareCall(query);) {
            callableStatement.setString(1, _name);
            callableStatement.setDouble(2, _priceFrom);
            callableStatement.setDouble(3, _priceTo);
            ResultSet rs = callableStatement.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = Double.parseDouble(rs.getString("price"));
                String image = rs.getString("image");
                products.add(new Product(id, name, price, image));
            }
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
        return products;
    }
}
