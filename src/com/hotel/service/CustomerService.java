package com.hotel.service;

import com.hotel.model.Customer;

import java.util.*;

public class CustomerService {
    // Key: Customer ID -> Value: Customer object
    private final Map<String, Customer> customerMap = new LinkedHashMap<>();

    public Customer registerCustomer(String name, String email, String phone) {
        String customerId = "CUST-" + (customerMap.size() + 101);
        Customer customer = new Customer(customerId, name, email, phone);
        customerMap.put(customerId, customer);
        return customer;
    }

    public void addCustomer(Customer customer) {
        customerMap.put(customer.getCustomerId(), customer);
    }

    public Customer getCustomer(String customerId) {
        return customerMap.get(customerId);
    }

    public Optional<Customer> findByEmail(String email) {
        return customerMap.values().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customerMap.values());
    }

    public void clearAndLoad(List<Customer> customers) {
        customerMap.clear();
        for (Customer c : customers) {
            customerMap.put(c.getCustomerId(), c);
        }
    }
}
