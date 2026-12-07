package vn.iotstar.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountModel {
    private Long id;
    private String email;
    private String fullName;
    private String images;
    private String address;
    private String password;
}
