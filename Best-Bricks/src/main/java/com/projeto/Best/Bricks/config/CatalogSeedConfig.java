package com.projeto.Best.Bricks.config;

import com.projeto.Best.Bricks.dao.CategoryDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.service.SlugUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Order(2)
public class CatalogSeedConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogSeedConfig.class);

    private final CategoryDAO categoryDAO;
    private final ProductDAO productDAO;
    private final ObjectMapper objectMapper;

    public CatalogSeedConfig(CategoryDAO categoryDAO,
                             ProductDAO productDAO,
                             ObjectMapper objectMapper) {
        this.categoryDAO = categoryDAO;
        this.productDAO = productDAO;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("data/catalog.json");
        if (!resource.exists()) {
            log.warn("Arquivo data/catalog.json nao encontrado; carga inicial ignorada.");
            return;
        }

        List<CategorySeed> seedData;
        try (InputStream is = resource.getInputStream()) {
            seedData = objectMapper.readValue(is, new TypeReference<>() {});
        }

        Map<String, Category> existingCategories = categoryDAO.listarTodasOrdenadas().stream()
                .collect(Collectors.toMap(Category::getSlug, c -> c));

        int insertedProducts = 0;

        for (CategorySeed catSeed : seedData) {
            Category category = existingCategories.get(catSeed.slug());
            if (category == null) {
                category = new Category();
                category.setName(catSeed.name());
                category.setSlug(catSeed.slug());
                category.setDescription(catSeed.description());
                category.setDisplayOrder(catSeed.displayOrder());
                category.setActive(true);
                category = categoryDAO.inserir(category);
                existingCategories.put(category.getSlug(), category);
            }

            for (ProductSeed pSeed : catSeed.products()) {
                if (productDAO.existePorSku(pSeed.sku())) {
                    continue;
                }
                Product product = new Product();
                product.setCategory(category);
                product.setSku(pSeed.sku());
                product.setName(pSeed.name());
                product.setSlug(SlugUtils.toSlug(pSeed.name() + "-" + pSeed.sku()));
                product.setDescription(pSeed.description());
                product.setPieceCount(pSeed.pieceCount());
                product.setRecommendedAge(pSeed.recommendedAge());
                product.setMinAge(pSeed.minAge());
                product.setOfficialPrice(pSeed.officialPrice());
                product.setStockQuantity(pSeed.stockQuantity());
                product.setFeatured(pSeed.featured());
                product.setNewRelease(pSeed.newRelease());
                product.setOnSale(true);
                product.setActive(true);
                product.setSourceReference(pSeed.sourceReference());
                product.setSourceCheckedAt(LocalDate.parse(pSeed.sourceCheckedAt()));
                product.setDataStatus(pSeed.dataStatus());

                List<String> images = pSeed.images();
                if (images != null) {
                    for (int i = 0; i < images.size(); i++) {
                        product.addImage(images.get(i), pSeed.name() + " - imagem " + (i + 1), i);
                    }
                }
                productDAO.inserir(product);
                insertedProducts++;
            }
        }

        if (insertedProducts > 0) {
            log.info("Catalogo inicial Best Bricks carregado com {} conjunto(s) LEGO verificados.", insertedProducts);
        }
    }

    public record CategorySeed(
            String name,
            String slug,
            String description,
            int displayOrder,
            List<ProductSeed> products
    ) {}

    public record ProductSeed(
            String sku,
            String name,
            String description,
            int pieceCount,
            String recommendedAge,
            int minAge,
            BigDecimal officialPrice,
            int stockQuantity,
            boolean featured,
            boolean newRelease,
            String sourceReference,
            String sourceCheckedAt,
            String dataStatus,
            List<String> images
    ) {}
}
