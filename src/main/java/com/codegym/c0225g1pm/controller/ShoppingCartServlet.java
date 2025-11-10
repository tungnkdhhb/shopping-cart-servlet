package com.codegym.c0225g1pm.controller;

import com.codegym.c0225g1pm.model.Item;
import com.codegym.c0225g1pm.model.Product;
import com.codegym.c0225g1pm.service.OrderService;
import com.codegym.c0225g1pm.service.ProductService;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "ShoppingCartServlet", urlPatterns = "/carts")
public class ShoppingCartServlet extends HttpServlet {

    private ProductService productService;
    private OrderService orderService;

    @Override
    public void init() {
        productService = new ProductService();
        orderService = new OrderService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }
        try {
            switch (action) {
                case "add":
                    showCart(request, response);
                    break;
                case "checkout":
                    checkout(request, response);
                    break;
                case "counter":
                    getCounter(request, response);
                    break;
                default:
                    //listProducts(request, response);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
        int id = Integer.parseInt(request.getParameter("id"));
        HttpSession session = request.getSession();
        if (session.getAttribute("cart") == null) {
            List<Item> cart = new ArrayList<Item>();
            Product product = productService.findById(id);
            cart.add(new Item(product, 1));
            session.setAttribute("cart", cart);
        } else {
            List<Item> cart = (List<Item>) session.getAttribute("cart");
            int index = getIndex(id, session);
            if (index == -1)
                cart.add(new Item(productService.findById(id), 1));
            else {
                int quantity = cart.get(index).getQuantity() + 1;
                cart.get(index).setQuantity(quantity);
            }
            session.setAttribute("cart", cart);
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("cart/list.jsp");
        dispatcher.forward(request, response);
    }

    private int getIndex(int id, HttpSession session) {
        List<Item> cart = (List<Item>) session.getAttribute("cart");
        for (int i = 0; i < cart.size(); i++) {
            Product product = cart.get(i).getProduct();
            if (product.getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void checkout(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
        HttpSession session = request.getSession();
        List<Item> cart = (List<Item>) session.getAttribute("cart");
        orderService.checkOut(cart);
        session.removeAttribute("cart");
        RequestDispatcher dispatcher = request.getRequestDispatcher("cart/list.jsp");
        dispatcher.forward(request, response);
    }

    private void getCounter(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {

        int outCounter = orderService.getCounter(20, 5);

    }
}