package com.example.LockingDemo.Service;

import com.example.LockingDemo.Entity.Product;
import com.example.LockingDemo.Repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
@Service
public class ProductService {
    @Autowired
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Product get(Long id){
        return repo.findById(id).orElseThrow(()->new RuntimeException("Not found"));
    }

    @Transactional
    public Product updateQuantity(Long id,int newQuantity){
        Product prod=repo.findById(id).orElseThrow(()->new RuntimeException("Not found"));
        prod.setQuantity(newQuantity);
        return repo.save(prod);
    }

    @Transactional
    protected void updateQuantityWithReadThenSave(Long id, int delta) {
        Product prod = repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));

        try {
            Thread.sleep(1000); //  simulate long DB work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        prod.setQuantity(prod.getQuantity() + delta);
        repo.save(prod);
    }



    @Transactional
    public void increaseQuantityWithRetry(Long id, int delta, int maxRetries) {
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                Product product = repo.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Product not found"));

                // 👇 Simulate long processing to keep transaction open
                try {
                    Thread.sleep(4000); // 4 seconds delay
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                product.setQuantity(product.getQuantity() + delta);
                repo.save(product);

                return; // success
            } catch (ObjectOptimisticLockingFailureException e) {
                attempt++;
                System.out.println(" Optimistic lock failed on attempt " + attempt + " for product " + id);
                if (attempt >= maxRetries) {
                    throw new RuntimeException(" Maximum retries reached for product id " + id, e);
                }

                try {
                    Thread.sleep(300); // small backoff before retry
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

}


