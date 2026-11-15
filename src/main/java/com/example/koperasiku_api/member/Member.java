
package com.example.koperasiku_api.member;

import com.example.koperasiku_api.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "members", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_no", nullable = false, unique = true, length = 30)
    private String memberNo;

    @Column(nullable = false, unique = true, length = 16)
    private String nik;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "birth_place", nullable = false, length = 100)
    private String birthPlace;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false, columnDefinition = "char(1)")
    private String gender;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @OneToMany(
            mappedBy = "member",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MemberAddress> addresses = new ArrayList<>();

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void addAddress(MemberAddress address) {
        addresses.add(address);
        address.setMember(this);
    }

    public void removeAddress(MemberAddress address) {
        addresses.remove(address);
        address.setMember(null);
    }

    public MemberAddress getAddress() {
        return addresses.isEmpty() ? null : addresses.get(0);
    }

    public void setAddress(MemberAddress address) {
        if (addresses.isEmpty()) {
            addAddress(address);
        } else {
            addresses.set(0, address);
            address.setMember(this);
        }
    }
}
