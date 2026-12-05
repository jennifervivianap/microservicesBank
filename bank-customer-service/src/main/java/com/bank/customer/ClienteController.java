package com.bank.customer;
import com.bank.customer.domain.Cliente;
import java.util.List;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/clientes")
public class ClienteController {
 private final ClienteRepository repo; private final RabbitTemplate rabbit;
 public ClienteController(ClienteRepository repo,RabbitTemplate rabbit){this.repo=repo;this.rabbit=rabbit;}
 @GetMapping public List<Cliente> listar(){return repo.findAll();}
 @GetMapping("/{id}") public Cliente obtener(@PathVariable Long id){return buscar(id);}
 @PostMapping public ResponseEntity<Cliente> crear(@RequestBody Cliente c){c.setId(null); Cliente saved=repo.save(c); publicar("CREADO",saved); return ResponseEntity.status(HttpStatus.CREATED).body(saved);}
 @PutMapping("/{id}") public Cliente actualizar(@PathVariable Long id,@RequestBody Cliente data){data.setId(id); Cliente saved=repo.save(data); publicar("ACTUALIZADO",saved); return saved;}
 @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id){Cliente c=buscar(id); repo.delete(c); publicar("ELIMINADO",c); return ResponseEntity.noContent().build();}
 private Cliente buscar(Long id){return repo.findById(id).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado: "+id));}
 private void publicar(String tipo,Cliente c){rabbit.convertAndSend("clientes.events", tipo + ":" + c.getClienteId() + ":" + c.getNombre() + ":" + c.getEstado());}
}
