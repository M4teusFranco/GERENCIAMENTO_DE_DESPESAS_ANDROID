package com.example.despesas_ac1;

import android.database.Cursor;import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {



    EditText edtDescricao, edtValor, edtData;
    Spinner spinnerCategoria, spinnerFormaPgto;
    CheckBox checkFoiPago;
    Button btnSalvar;
    ListView listViewDespesas;
    BancoHelper databaseHelper;
    ArrayAdapter<String> adapter;


    ArrayList<String> listaDespesas;
    ArrayList<Integer> listaIds;

    private void carregarDespesas() {

        Cursor cursor = databaseHelper.listarDespesas();
        listaDespesas = new ArrayList<>();
        listaIds = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String descricao = cursor.getString(1);
                String valor = cursor.getString(2);
                String data = cursor.getString(3);
                String categoria = cursor.getString(4);
                String formaPgto = cursor.getString(5);
                String foiPago = cursor.getString(6);
                listaDespesas.add(id + " - " + descricao + " - R$ " + valor + " - " + data + " - " +
                        categoria + " - " + formaPgto + " - " + foiPago);
                listaIds.add(id);
            } while (cursor.moveToNext());
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaDespesas);
        listViewDespesas.setAdapter(adapter);
    }

    private void configurarSpinnerCategorias() {
        String[] categorias = {"Alimentação", "Transporte", "Lazer", "Saúde", "Contas"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);

    }

    private void configurarSpinnerFormaPgto() {
        String[] formaPgtos = {"Dinheiro", "Pix", "Débito", "Crédito"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                formaPgtos
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFormaPgto.setAdapter(adapter);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        try
        {
            edtDescricao = findViewById(R.id.edtDescricao);
            edtValor = findViewById(R.id.edtValor);
            edtData = findViewById(R.id.edtData);
            spinnerCategoria = findViewById(R.id.spinnerCategoria);
            configurarSpinnerCategorias();
            spinnerFormaPgto = findViewById(R.id.spinnerFormaPgto);
            configurarSpinnerFormaPgto();
            checkFoiPago = findViewById(R.id.checkFoiPago);
            btnSalvar = findViewById(R.id.btnSalvar);
            listViewDespesas = findViewById(R.id.listViewDespesas);

            databaseHelper = new BancoHelper(this);

            btnSalvar.setOnClickListener(v -> {
                String descricao = edtDescricao.getText().toString();
                String valor = edtValor.getText().toString();
                String data = edtData.getText().toString();
                String categoria = spinnerCategoria.getSelectedItem().toString();
                String formaPgto = spinnerFormaPgto.getSelectedItem().toString();
                String foiPago = checkFoiPago.isChecked() ?"Já foi pago" : "Ainda não foi pago";

                if (!descricao.isEmpty() && !valor.isEmpty() && !categoria.isEmpty() && !data.isEmpty()) {
                    long resultado = databaseHelper.inserirDespesa(descricao, valor, categoria, data, formaPgto, foiPago);
                    if (resultado != -1) {
                        Toast.makeText(this, "Despesa salva!", Toast.LENGTH_SHORT).show();
                        edtDescricao.setText("");
                        edtValor.setText("");
                        edtData.setText("");
                        spinnerCategoria.setSelection(0);
                        spinnerFormaPgto.setSelection(0);
                        checkFoiPago.setChecked(false);
                        carregarDespesas();
                    } else {
                        Toast.makeText(this, "Erro ao salvar!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                }
            });
            listViewDespesas.setOnItemClickListener((parent, view, position, id) -> {
                int despesaId = listaIds.get(position);
                String descricao = listaDespesas.get(position).split(" - ")[1];
                String valor = listaDespesas.get(position).split(" - ")[2];
                String data = listaDespesas.get(position).split(" - ")[3];
                String categoria = listaDespesas.get(position).split(" - ")[4];
                String formaPgto = listaDespesas.get(position).split(" - ")[5];
                String foiPago = listaDespesas.get(position).split(" - ")[6];

                edtDescricao.setText(descricao);
                edtValor.setText(valor);
                edtData.setText(data);
                int posSpinner = adapter.getPosition(categoria);
                spinnerCategoria.setSelection(position);
                int posSpinner2 = adapter.getPosition(formaPgto);
                spinnerFormaPgto.setSelection(position);
                checkFoiPago.setChecked(foiPago.equals("Já foi pago"));

                btnSalvar.setText("Atualizar");

                btnSalvar.setOnClickListener(v ->
                {
                    String novoDescricao = edtDescricao.getText().toString();
                    String novoValor = edtValor.getText().toString();
                    String novoData = edtData.getText().toString();
                    String novoCategoria = spinnerCategoria.getSelectedItem().toString();
                    String novoFormaPgto = spinnerFormaPgto.getSelectedItem().toString();
                    String novoFoiPago = checkFoiPago.isChecked() ? "Já viu no cinema" : "Não viu no cinema";

                    if (!novoDescricao.isEmpty() && !novoValor.isEmpty() && !novoData.isEmpty() && !novoCategoria.isEmpty()) {
                        int resultado = databaseHelper.atualizarDespesa(despesaId, novoDescricao, novoValor, novoData, novoCategoria, novoFormaPgto, novoFoiPago);
                        if (resultado > 0) {
                            Toast.makeText(this, "Despesa atualizada!", Toast.LENGTH_SHORT).show();
                            carregarDespesas();

                            edtDescricao.setText("");
                            edtValor.setText("");
                            edtData.setText("");
                            spinnerCategoria.setSelection(0);
                            spinnerFormaPgto.setSelection(0);
                            checkFoiPago.setText("");
                            btnSalvar.setText("Salvar");
                        } else {
                            Toast.makeText(this, "Erro ao atualizar!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                listViewDespesas.setOnItemLongClickListener((adapterView, view1, pos, l) -> {
                    int idDespesa = listaIds.get(pos);
                    int deletado = databaseHelper.excluirDespesas(idDespesa);
                    if (deletado > 0) {
                        Toast.makeText(this, "Despesa excluída!", Toast.LENGTH_SHORT).show();
                        carregarDespesas();
                    }
                    return true;
                });
            });
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}