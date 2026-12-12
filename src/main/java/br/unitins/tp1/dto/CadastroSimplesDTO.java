package br.unitins.tp1.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import br.unitins.tp1.validation.Cpf;
public record CadastroSimplesDTO(@NotBlank @Size(max=120) String nome,@NotBlank @Email String email,@NotBlank @Size(min=8,max=128) String senha,@Cpf String cpf) {}
