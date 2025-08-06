package sit.int221.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Formula;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "brand")
public class Brand {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 30)
    private String name;

    @Column(name = "websiteUrl", length = 40)
    private String websiteUrl;

    @ColumnDefault("1")
    @Column(name = "isActive", nullable = false)
    private Boolean isActive = true;

    @Column(name = "countryOfOrigin", length = 80)
    private String countryOfOrigin;


    @CreationTimestamp
    @Column(name = "createdOn", nullable = false, insertable = false, updatable = false)
    private Instant createdOn;

    @UpdateTimestamp
    @Column(name = "updatedOn", nullable = false, insertable = false)
    private Instant updatedOn;

    @OneToMany(mappedBy = "brand")
    private List<Saleitem> saleitems;

    @Formula("(SELECT COUNT(*) FROM saleitem s WHERE s.brand_id = id)")
    private Integer noOfSaleItems;

}