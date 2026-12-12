package br.unitins.tp1.dto;
import java.util.List;
import br.unitins.tp1.validation.Cpf;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record CadastroCompletoDTO(@NotBlank @Size(max=120) String nome,@NotBlank @Email String email,@NotBlank @Size(min=8,max=128) String senha,@NotBlank @Cpf String cpf,@Size(max=30) String telefone,@Valid List<EnderecoDTO> enderecos) {}
