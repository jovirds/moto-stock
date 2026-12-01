package dev.gui.moto_stock.modules.catalog.controller;

import dev.gui.moto_stock.core.security.CustomUserDetails;
import dev.gui.moto_stock.core.security.JwtTokenProvider;
import dev.gui.moto_stock.modules.catalog.entity.Category;
import dev.gui.moto_stock.modules.catalog.entity.Product;
import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductFavoriteRepository;
import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
import dev.gui.moto_stock.modules.partner.entity.Supplier;
import dev.gui.moto_stock.modules.partner.repository.SupplierRepository;
import dev.gui.moto_stock.modules.user.entity.User;
import dev.gui.moto_stock.modules.user.entity.enums.AppRole;
import dev.gui.moto_stock.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductFavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductFavoriteRepository productFavoriteRepository;

    private User employeeA;
    private User employeeB;
    private Product activeProduct;
    private Product inactiveProduct;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() {
        productFavoriteRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        supplierRepository.deleteAll();
        userRepository.deleteAll();

        employeeA = userRepository.save(User.builder()
                .name("Funcionário A")
                .email("a@motostock.dev")
                .password("encoded-pass")
                .role(AppRole.EMPLOYEE)
                .build());

        employeeB = userRepository.save(User.builder()
                .name("Funcionário B")
                .email("b@motostock.dev")
                .password("encoded-pass")
                .role(AppRole.EMPLOYEE)
                .build());

        Category category = categoryRepository.save(Category.builder()
                .name("Capacetes")
                .description("Capacetes esportivos")
                .build());

        Supplier supplier = supplierRepository.save(Supplier.builder()
                .name("Fornecedor Moto")
                .cnpj("12345678000199")
                .email("fornecedor@motostock.dev")
                .phone("85999999999")
                .address("Rua Central, 100")
                .build());

        activeProduct = productRepository.save(Product.builder()
                .name("Capacete LS2")
                .description("Capacete fechado")
                .brand("LS2")
                .compatibleModel("Universal")
                .barcode("789000000001")
                .sku("SKU-001")
                .costPrice(new BigDecimal("300.00"))
                .salePrice(new BigDecimal("499.90"))
                .stockQuantity(15)
                .minStock(3)
                .isActive(true)
                .category(category)
                .supplier(supplier)
                .build());

        inactiveProduct = productRepository.save(Product.builder()
                .name("Capacete Inativo")
                .description("Descontinuado")
                .brand("LS2")
                .compatibleModel("Universal")
                .barcode("789000000002")
                .sku("SKU-002")
                .costPrice(new BigDecimal("200.00"))
                .salePrice(new BigDecimal("350.00"))
                .stockQuantity(0)
                .minStock(1)
                .isActive(false)
                .category(category)
                .supplier(supplier)
                .build());

        tokenA = generateToken(employeeA);
        tokenB = generateToken(employeeB);
    }

    private String generateToken(User user) {
        CustomUserDetails details = new CustomUserDetails(user);
        return jwtTokenProvider.generateToken(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities())
        );
    }

    @Test
    void endpoints_ShouldReturn401_WhenUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/products/{id}/favorite", activeProduct.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/products/{id}/favorite", activeProduct.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/products/favorites"))
                .andExpect(status().isUnauthorized());
    }
}
