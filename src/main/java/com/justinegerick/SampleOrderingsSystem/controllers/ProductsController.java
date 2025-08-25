package com.justinegerick.SampleOrderingsSystem.controllers;


import com.justinegerick.SampleOrderingsSystem.models.Product;
import com.justinegerick.SampleOrderingsSystem.models.dto.ProductDTO;
import com.justinegerick.SampleOrderingsSystem.repos.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductsController<ProductDto> {

    @Autowired
    private ProductRepository productRepository;


    @GetMapping({"" , "/"})
     public String showProductList (Model model) {
         List<Product> products = productRepository.findAll();
         model.addAttribute("products", products);
         return  "products/index";
     }

    @GetMapping({"/create"})
        public String showCreatePage (Model model) {
        ProductDTO productDTO = new ProductDTO();
        model.addAttribute("productDTO", productDTO);
        return  "products/CreateProduct";
    }

    @PostMapping("/create")
    public String createProduct( @Valid @ModelAttribute ProductDTO productDTO,
                                 BindingResult result) {

        if (productDTO.getImageFile().isEmpty()){
            result.addError(new FieldError("productDto","imageFile","The image File is required"));
        }

        if (result.hasErrors()){
            return "products/CreateProduct";
        }

        //save image File
        MultipartFile image = productDTO.getImageFile();
        Date createAt = new Date();
        String storageFileName = createAt.getTime() + "_" + image.getOriginalFilename();

        try {
            String uploadDir = "public/images/";
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)){
                Files.createDirectories(uploadPath);

             }
            try (InputStream inputStream = image.getInputStream()) {
                Files.copy(inputStream, Paths.get(uploadDir,storageFileName),
                        StandardCopyOption.REPLACE_EXISTING);
            }

        }catch (Exception ex){
            System.out.println("Exception: " + ex.getMessage());
        }

        Product product = new Product();
        product.setName(productDTO.getName());
        product.setBrand(productDTO.getBrand());
        product.setCategory(productDTO.getCategory());
        product.setPrice(productDTO.getPrice())  ;
        product.setDescription(productDTO.getDescription());
        product.setCreatedAt(createAt);
        product.setImageFileName(storageFileName);

        productRepository.save(product);

        return"redirect:/products";

        }
        @GetMapping("/edit")
        public String showEditPage (Model model,
                                     @RequestParam int id)  {

            try{
                Product product = productRepository.findById(id).get();
                model.addAttribute("product", product);

                ProductDTO productDTO = new ProductDTO();
                productDTO.setName(product.getName());
                productDTO.setBrand(product.getBrand());
                productDTO.setCategory(product.getCategory());
                productDTO.setPrice(product.getPrice());
                productDTO.setDescription(product.getDescription());

                model.addAttribute( "productDTO" , productDTO);

            }
            catch(Exception ex){
                System.out.println("Exception: " + ex.getMessage());
                return "redirect:/products";

            }

                return  "products/EditProduct";
        }

        @PostMapping("/edit")
        public String updateProduct(Model model,
                                    @RequestParam int id,
                                    @Valid@ModelAttribute ProductDTO productDTO,
                                    BindingResult result) {
            try {
                Product product = productRepository.findById(id).get();
                model.addAttribute("product", product);

                if (result.hasErrors()){
                    return  "products/EditProduct";
                }

                if (!productDTO.getImageFile().isEmpty()){
                    //delete  old image
                    String uploadDir = "public/images";
                    Path oldImagePath = Paths.get(uploadDir + product.getImageFileName());

                 try{
                     Files.delete((oldImagePath));
                 }
                 catch (Exception ex) {
                     System.out.println("Exception: " + ex.getMessage());
                 }
                 //save new image file
                  MultipartFile image = productDTO.getImageFile();
                  Date createdAt = new Date();
                  String storageFileName = createdAt.getTime() + "_" + image.getOriginalFilename();

                  try(InputStream inputStream = image.getInputStream()){
                      Files.copy(inputStream,Paths.get(uploadDir , storageFileName),
                            StandardCopyOption.REPLACE_EXISTING);
                  }

                  product.setImageFileName(storageFileName);
                }
                product.setName(productDTO.getName());
                product.setBrand(productDTO.getBrand());
                product.setCategory(productDTO.getCategory());
                product.setPrice(productDTO.getPrice());
                product.setDescription(productDTO.getDescription());

                productRepository.save(product);
            }
            catch (Exception ex){
                System.out.println("Exception: " + ex.getMessage());
            }

            return "redirect:/products";
        }
        @GetMapping("/delete")
        public String deleteProduct (@RequestParam int id){

            try {
                Product product = productRepository.findById(id).get();

                //delete product image
                Path imagePath = Paths.get("public/image" + product.getImageFileName());

                try {
                    Files.delete(imagePath);
                }
                catch (Exception exception) {
                    System.out.println("Exception: " + exception.getMessage());
                }

                //delete the product
                productRepository.delete(product);
            }
            catch (Exception exception) {
                System.out.println("Exception: " + exception.getMessage());
            }

            return  "redirect:/products";
        }

}


