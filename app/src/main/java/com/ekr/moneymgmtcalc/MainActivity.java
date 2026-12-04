package com.ekr.moneymgmtcalc;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ScrollView calculatorContainer;
    private TextView errorMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        calculatorContainer = findViewById(R.id.calculator_container);
        errorMessage = findViewById(R.id.error_message);

        Button btnSIPCalculator = findViewById(R.id.btn_sip_calculator);
        Button btnEMICalculator = findViewById(R.id.btn_emi_calculator);
        Button btnWithdrawalCalculator = findViewById(R.id.btn_withdrawal_calculator);
        Button btnDebtRepaymentCalculator = findViewById(R.id.btn_debt_repayment_calculator);
        Button btnLumpsumCalculator = findViewById(R.id.btn_lumpsum_calculator);
        Button btnFDCalculator = findViewById(R.id.btn_fd_calculator);

        btnSIPCalculator.setOnClickListener(v -> showCalculator(R.id.sip_calculator_section));
        btnEMICalculator.setOnClickListener(v -> showCalculator(R.id.emi_calculator_section));
        btnWithdrawalCalculator.setOnClickListener(v -> showCalculator(R.id.withdrawal_calculator_section));
        btnDebtRepaymentCalculator.setOnClickListener(v -> showCalculator(R.id.debt_repayment_calculator_section));
        btnLumpsumCalculator.setOnClickListener(v -> showCalculator(R.id.lumpsum_calculator_section));
        btnFDCalculator.setOnClickListener(v -> showCalculator(R.id.fd_calculator_section));

        findViewById(R.id.calculate_sip).setOnClickListener(v -> calculateSIP());
        findViewById(R.id.calculate_emi).setOnClickListener(v -> calculateEMI());
        findViewById(R.id.calculate_withdrawal).setOnClickListener(v -> calculateWithdrawals());
        findViewById(R.id.calculate_loan_repayment).setOnClickListener(v -> calculateDebtRepayment());
        findViewById(R.id.calculate_lumpsum).setOnClickListener(v -> calculateLumpsum());
        findViewById(R.id.calculate_fd).setOnClickListener(v -> calculateFD());
    }

    private void showCalculator(int calculatorSectionId) {
        calculatorContainer.setVisibility(View.VISIBLE);
        hideAllCalculatorSections();
        findViewById(calculatorSectionId).setVisibility(View.VISIBLE);
        errorMessage.setVisibility(View.GONE);
    }

    private void hideAllCalculatorSections() {
        findViewById(R.id.sip_calculator_section).setVisibility(View.GONE);
        findViewById(R.id.emi_calculator_section).setVisibility(View.GONE);
        findViewById(R.id.withdrawal_calculator_section).setVisibility(View.GONE);
        findViewById(R.id.debt_repayment_calculator_section).setVisibility(View.GONE);
        findViewById(R.id.lumpsum_calculator_section).setVisibility(View.GONE);
        findViewById(R.id.fd_calculator_section).setVisibility(View.GONE);
    }

    private boolean validateInputs(String... inputs) {
        for (String input : inputs) {
            if (input.isEmpty() || Double.parseDouble(input) <= 0) {
                return false;
            }
        }
        return true;
    }

    private void displayErrorMessage(String message) {
        errorMessage.setText(message);
        errorMessage.setVisibility(View.VISIBLE);

        // Hide the error message after 5 seconds
        new Handler().postDelayed(() -> errorMessage.setVisibility(View.GONE), 5000); // 5000 milliseconds = 5 seconds
    }

    private void calculateSIP() {
        EditText sipAmountInput = findViewById(R.id.sip_amount);
        EditText sipRateInput = findViewById(R.id.sip_rate);
        EditText sipYearsInput = findViewById(R.id.sip_years);
        TextView sipResult = findViewById(R.id.sip_result);

        try {
            String amountStr = sipAmountInput.getText().toString();
            String rateStr = sipRateInput.getText().toString();
            String yearsStr = sipYearsInput.getText().toString();

            if (!validateInputs(amountStr, rateStr, yearsStr)) {
                throw new IllegalArgumentException("Invalid inputs");
            }

            double sipAmount = Double.parseDouble(amountStr);
            double sipRate = Double.parseDouble(rateStr);
            int sipYears = Integer.parseInt(yearsStr);

            double rate = sipRate / 100 / 12;
            int months = sipYears * 12;
            double maturityAmount = sipAmount * ((Math.pow(1 + rate, months) - 1) / rate) * (1 + rate);

            sipResult.setText(String.format("Maturity Amount: ₹%.2f", maturityAmount));
            errorMessage.setVisibility(View.GONE);
        } catch (Exception e) {
            displayErrorMessage("Please enter valid SIP values greater than zero.");
        }
    }

    private void calculateEMI() {
        EditText loanAmountInput = findViewById(R.id.loan_amount);
        EditText loanRateInput = findViewById(R.id.loan_rate);
        EditText loanYearsInput = findViewById(R.id.loan_years);
        TextView emiResult = findViewById(R.id.emi_result);

        try {
            String amountStr = loanAmountInput.getText().toString();
            String rateStr = loanRateInput.getText().toString();
            String yearsStr = loanYearsInput.getText().toString();

            if (!validateInputs(amountStr, rateStr, yearsStr)) {
                throw new IllegalArgumentException("Invalid inputs");
            }

            double loanAmount = Double.parseDouble(amountStr);
            double loanRate = Double.parseDouble(rateStr);
            int loanYears = Integer.parseInt(yearsStr);

            double monthlyRate = loanRate / 100 / 12;
            int months = loanYears * 12;
            double emi = (loanAmount * monthlyRate * Math.pow(1 + monthlyRate, months)) / (Math.pow(1 + monthlyRate, months) - 1);
            double totalRepayment = emi * months;

            emiResult.setText(String.format("EMI: ₹%.2f\nTotal Repayment: ₹%.2f", emi, totalRepayment));
            errorMessage.setVisibility(View.GONE);
        } catch (Exception e) {
            displayErrorMessage("Please enter valid EMI values greater than zero.");
        }
    }

    private void calculateWithdrawals() {
        EditText initialAmountInput = findViewById(R.id.initial_amount);
        EditText withdrawalInput = findViewById(R.id.withdrawal);
        EditText interestRateInput = findViewById(R.id.interest_rate);
        EditText withdrawalYearsInput = findViewById(R.id.withdrawal_years);
        TextView withdrawalResult = findViewById(R.id.withdrawal_result);

        try {
            String initialStr = initialAmountInput.getText().toString();
            String withdrawalStr = withdrawalInput.getText().toString();
            String rateStr = interestRateInput.getText().toString();
            String yearsStr = withdrawalYearsInput.getText().toString();

            if (!validateInputs(initialStr, withdrawalStr, rateStr, yearsStr)) {
                throw new IllegalArgumentException("Invalid inputs");
            }

            double initialAmount = Double.parseDouble(initialStr);
            double withdrawal = Double.parseDouble(withdrawalStr);
            double interestRate = Double.parseDouble(rateStr);
            int years = Integer.parseInt(yearsStr);

            double quarterlyRate = interestRate / 4 / 100;
            int months = years * 12;
            double balance = initialAmount;

            for (int month = 1; month <= months; month++) {
                balance -= withdrawal;
                if (month % 3 == 0) {
                    balance += balance * quarterlyRate;
                }
                if (balance <= 0) {
                    withdrawalResult.setText(String.format("Balance depleted in month %d.", month));
                    errorMessage.setVisibility(View.GONE);
                    return;
                }
            }

            withdrawalResult.setText(String.format("Total balance after %d years: ₹%.2f", years, balance));
            errorMessage.setVisibility(View.GONE);
        } catch (Exception e) {
            displayErrorMessage("Please enter valid withdrawal values greater than zero.");
        }
    }

    private void calculateDebtRepayment() {
        EditText debtAmountInput = findViewById(R.id.debt_amount);
        EditText debtRateInput = findViewById(R.id.debt_rate);
        EditText monthlyPaymentInput = findViewById(R.id.monthly_payment);
        TextView debtResult = findViewById(R.id.debt_result);

        try {
            double debtAmount = Double.parseDouble(debtAmountInput.getText().toString());
            double debtRate = Double.parseDouble(debtRateInput.getText().toString());
            double monthlyPayment = Double.parseDouble(monthlyPaymentInput.getText().toString());

            if (debtAmount <= 0 || debtRate <= 0 || monthlyPayment <= 0) {
                displayErrorMessage("Please enter positive values for debt, rate, and payment.");
                debtResult.setVisibility(View.GONE);
                return;
            }

            double monthlyRate = debtRate / 12 / 100;
            double debt = debtAmount;
            int month = 0;

            if (monthlyPayment <= debt * monthlyRate) {
                displayErrorMessage("Monthly payment is too low to cover the interest. Loan can never be paid.");
                debtResult.setVisibility(View.GONE);
                return;
            }

            while (debt > 0) {
                debt += debt * monthlyRate - monthlyPayment;
                month++;

                if (debt >= debtAmount) {
                    debtResult.setText("Loan can never be paid.");
                    debtResult.setVisibility(View.VISIBLE);
                    errorMessage.setVisibility(View.GONE);
                    return;
                }

                if (month > 1200) { // Limit to 100 years for calculation
                    debtResult.setText("Calculation exceeds realistic limits. Loan can never be paid.");
                    debtResult.setVisibility(View.VISIBLE);
                    errorMessage.setVisibility(View.GONE);
                    return;
                }
            }

            debtResult.setText(String.format("Debt paid off in %d months.", month));
            debtResult.setVisibility(View.VISIBLE);
            errorMessage.setVisibility(View.GONE);
        } catch (NumberFormatException e) {
            displayErrorMessage("Please enter valid debt values.");
            debtResult.setVisibility(View.GONE);
        }
    }

    private void calculateLumpsum() {
        EditText lumpsumAmountInput = findViewById(R.id.lumpsum_amount);
        EditText lumpsumRateInput = findViewById(R.id.lumpsum_rate);
        EditText lumpsumYearsInput = findViewById(R.id.lumpsum_years);
        TextView lumpsumResult = findViewById(R.id.lumpsum_result);

        try {
            String amountStr = lumpsumAmountInput.getText().toString();
            String rateStr = lumpsumRateInput.getText().toString();
            String yearsStr = lumpsumYearsInput.getText().toString();

            if (!validateInputs(amountStr, rateStr, yearsStr)) {
                throw new IllegalArgumentException("Invalid inputs");
            }

            double principal = Double.parseDouble(amountStr);
            double annualRate = Double.parseDouble(rateStr);
            int years = Integer.parseInt(yearsStr);

            double maturityAmount = principal * Math.pow(1 + (annualRate / 100), years);

            lumpsumResult.setText(String.format("Maturity Amount: ₹%.2f", maturityAmount));
            errorMessage.setVisibility(View.GONE);
        } catch (Exception e) {
            displayErrorMessage("Please enter valid lumpsum values greater than zero.");
        }
    }

    private void calculateFD() {
        EditText fdAmountInput = findViewById(R.id.fd_amount);
        EditText fdRateInput = findViewById(R.id.fd_rate);
        EditText fdYearsInput = findViewById(R.id.fd_years);
        RadioGroup fdFrequencyGroup = findViewById(R.id.fd_frequency_group);
        TextView fdResult = findViewById(R.id.fd_result);

        try {
            // Parse input values
            double amount = Double.parseDouble(fdAmountInput.getText().toString().trim());
            double rate = Double.parseDouble(fdRateInput.getText().toString().trim());
            int years = Integer.parseInt(fdYearsInput.getText().toString().trim());

            // Validate inputs
            if (amount <= 0 || rate <= 0 || years <= 0) {
                throw new IllegalArgumentException("All values must be greater than zero.");
            }

            // Get selected frequency from RadioGroup
            int selectedId = fdFrequencyGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                throw new IllegalArgumentException("Please select a compounding frequency.");
            }
            RadioButton selectedRadioButton = findViewById(selectedId);
            String frequency = selectedRadioButton.getText().toString().toLowerCase();

            // Calculate maturity amount based on frequency
            double maturityAmount;
            if (frequency.equals("monthly")) {
                double monthlyRate = rate / 100 / 12;
                maturityAmount = amount * Math.pow(1 + monthlyRate, 12 * years);
            } else if (frequency.equals("quarterly")) {
                double quarterlyRate = rate / 100 / 4;
                maturityAmount = amount * Math.pow(1 + quarterlyRate, 4 * years);
            } else if (frequency.equals("yearly")) {
                double yearlyRate = rate / 100;
                maturityAmount = amount * Math.pow(1 + yearlyRate, years);
            } else {
                throw new IllegalArgumentException("Invalid frequency. Use 'monthly' or 'yearly'.");
            }

            // Display result
            fdResult.setText(String.format("Maturity Amount: ₹%.2f", maturityAmount));
            fdResult.setVisibility(View.VISIBLE);
            errorMessage.setVisibility(View.GONE);

        } catch (NumberFormatException e) {
            displayErrorMessage("Please enter valid numeric values for amount, rate, and years.");
            fdResult.setVisibility(View.GONE);
        } catch (IllegalArgumentException e) {
            displayErrorMessage(e.getMessage());
            fdResult.setVisibility(View.GONE);
        }
    }

}