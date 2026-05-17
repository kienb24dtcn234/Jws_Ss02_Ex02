package re.exam.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

// Trong thiết kế RESTful, phương thức POST thường được dùng để gửi yêu cầu
// tạo mới một tài nguyên trên server. Mỗi lần client gọi POST, phía server
// có thể ghi nhận thêm một bản ghi mới, nên POST không đảm bảo tính idempotent:
// cùng một request nếu gửi nhiều lần có thể dẫn tới nhiều lần tạo dữ liệu.
//
// Ngược lại, PUT được dùng để thao tác với một tài nguyên đã biết trước vị trí
// (ví dụ /api/customers/{id}). Đặc điểm của PUT là idempotent: dù client gửi
// cùng một nội dung update lặp đi lặp lại thì trạng thái cuối cùng của tài
// nguyên vẫn giống nhau, không bị nhân bản thêm bản ghi.
//
// Ở bài toán ban đầu, việc gộp logic "tạo mới" và "cập nhật" chung vào một
// endpoint dùng POST khiến khi ID không tồn tại, hệ thống lại thêm mới khách
// hàng. Nếu người dùng vô tình gửi lại request nhiều lần (hoặc thao tác nhanh),
// hệ quả là xuất hiện nhiều bản ghi trùng thông tin, làm dữ liệu thiếu nhất quán.

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {
        private Long id;
        private String name;
        private String email;

        public Customer() {
        }

        public Customer(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // POST: tạo khách hàng mới
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        customer.setId(nextId.getAndIncrement());
        customers.add(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // PUT: cập nhật khách hàng theo id
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer customer) {

        Optional<Customer> existingCustomer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (existingCustomer.isPresent()) {
            Customer c = existingCustomer.get();
            c.setName(customer.getName());
            c.setEmail(customer.getEmail());
            return new ResponseEntity<>(c, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
