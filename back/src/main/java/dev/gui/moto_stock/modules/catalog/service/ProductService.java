    package dev.gui.moto_stock.modules.catalog.service;

    import dev.gui.moto_stock.modules.catalog.dto.request.CategoryRequest;
    import dev.gui.moto_stock.modules.catalog.dto.request.ProductRequest;
    import dev.gui.moto_stock.modules.catalog.dto.response.ProductResponse;
    import dev.gui.moto_stock.modules.catalog.entity.Category;
    import dev.gui.moto_stock.modules.catalog.entity.Product;
    import dev.gui.moto_stock.modules.catalog.mapper.CategoryMapper;
    import dev.gui.moto_stock.modules.catalog.mapper.ProductMapper;
    import dev.gui.moto_stock.modules.catalog.repository.CategoryRepository;
    import dev.gui.moto_stock.modules.catalog.repository.ProductRepository;
    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.List;
    import java.util.Optional;

    @Service
    @RequiredArgsConstructor
    public class ProductService {

        private final ProductRepository productRepository;

        private final ProductMapper productMapper;

        private final CategoryMapper categoryMapper;

        private final CategoryRepository categoryRepository;

        //POST
        @Transactional
        public ProductResponse createProduct(ProductRequest product, CategoryRequest categoryRequest){

            if(productRepository.findBySKU(product.SKU()).isPresent()){
                throw new IllegalArgumentException("Já existe um produto cadastrado com o SKU: " + product.SKU());
            }

            if (productRepository.findByBarcode(product.barcode()).isPresent()) {
                throw new IllegalArgumentException("Já existe um produto cadastrado com o código de barras: " + product.barcode());
            }

            Category category = categoryRepository.findById(product.categoryId())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + product.categoryId()));

            Product productToSave = productMapper.toEntity(product, category);
            productToSave.setIsActive(true);
            Product savedProduct = productRepository.save(productToSave);

            return productMapper.toResponse(savedProduct);
        }

        //GET
        public List<ProductResponse> listAllProducts(){
            return productRepository.findAll()
                    .stream()
                    .map(productMapper::toResponse)
                    .toList();
        }

        public ProductResponse listProductById(Long id){
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: "+ id));

            return productMapper.toResponse(product);
        }

        public List<ProductResponse> listProductsWithLowStock() {
            return productRepository.findProductsWithLowStock()
                    .stream()
                    .map(productMapper::toResponse)
                    .toList();
        }

        public List<ProductResponse> listProductsByCategory(Long categoryId) {
            return productRepository.findByCategoryId(categoryId)
                    .stream()
                    .map(productMapper::toResponse)
                    .toList();
        }

        public ProductResponse findProductBySku(String sku) {
            Product product = productRepository.findBySKU(sku)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com o SKU: " + sku));

            return productMapper.toResponse(product);
        }

        public ProductResponse findProductByBarcode(String barcode) {
            Product product = productRepository.findByBarcode(barcode)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com o código de barras: " + barcode));

            return productMapper.toResponse(product);
        }

        //UPDATE
        @Transactional
        public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
            Product existingProduct = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: " + id));

            if (!existingProduct.getSKU().equals(productRequest.SKU()) &&
                    productRepository.findBySKU(productRequest.SKU()).isPresent()) {
                throw new IllegalArgumentException("Já existe outro produto cadastrado com o SKU: " + productRequest.SKU());
            }

            if (!existingProduct.getBarcode().equals(productRequest.barcode()) &&
                    productRepository.findByBarcode(productRequest.barcode()).isPresent()) {
                throw new IllegalArgumentException("Já existe outro produto cadastrado com o código de barras: " + productRequest.barcode());
            }

            Category category = categoryRepository.findById(productRequest.categoryId())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada com o ID: " + productRequest.categoryId()));

            productMapper.updateEntityFromRequest(productRequest, existingProduct, category);
            Product updatedProduct = productRepository.save(existingProduct);
            return productMapper.toResponse(updatedProduct);
        }


        //DELETE
        @Transactional
        public void deleteProduct(Long id) {
            Product existingProduct = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: " + id));

            if (!existingProduct.getIsActive()) {
                throw new IllegalStateException("Este produto já está inativo no sistema.");
            }

            existingProduct.setIsActive(false);
            productRepository.save(existingProduct);
        }
    }
