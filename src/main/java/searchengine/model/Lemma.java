package searchengine.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "lemma", indexes = {@Index(name = "lemma_index", columnList =  "lemma")})
@NoArgsConstructor
@AllArgsConstructor
public class Lemma implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private SiteModel sitePageId;

    private String lemma;
    private int frequency;

    @OneToMany(mappedBy = "lemma",cascade = CascadeType.ALL)
    private List<IndexSearch> index = new ArrayList<>();

    public Lemma(SiteModel sitePageId, String lemma, int frequency) {
        this.sitePageId = sitePageId;
        this.lemma = lemma;
        this.frequency = frequency;
    }
}
