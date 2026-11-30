package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.dto.AddressForm;
import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InsufficientStockException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.Address;
import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.service.CartService;
import com.projeto.Best.Bricks.service.CustomerService;
import com.projeto.Best.Bricks.service.OrderService;
import com.projeto.Best.Bricks.service.PixQrService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CheckoutController {

    private final CartService cartService;
    private final CustomerService customerService;
    private final OrderService orderService;
    private final PixQrService pixQrService;

    public CheckoutController(CartService cartService,
                              CustomerService customerService,
                              OrderService orderService,
                              PixQrService pixQrService) {
        this.cartService = cartService;
        this.customerService = customerService;
        this.orderService = orderService;
        this.pixQrService = pixQrService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        Customer customer = customerService.findByEmail(authentication.getName());
        Cart cart = cartService.getOrCreateCart(customer, null);
        if (cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Adicione itens ao carrinho antes de iniciar o checkout.");
            return "redirect:/carrinho";
        }

        List<Address> addresses = customerService.findAddresses(customer);
        CheckoutForm form = new CheckoutForm();
        addresses.stream().filter(Address::isDefaultAddress).findFirst()
                .or(() -> addresses.stream().findFirst())
                .ifPresent(a -> form.setAddressId(a.getId()));

        model.addAttribute("cart", cart);
        model.addAttribute("addresses", addresses);
        model.addAttribute("checkoutForm", form);
        model.addAttribute("addressForm", new AddressForm());
        return "checkout/index";
    }

    @PostMapping("/checkout/endereco")
    public String addAddressDuringCheckout(@Valid @ModelAttribute("addressForm") AddressForm addressForm,
                                           BindingResult bindingResult,
                                           Authentication authentication,
                                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Verifique os campos do novo endereço.");
            return "redirect:/checkout";
        }
        Customer customer = customerService.findByEmail(authentication.getName());
        customerService.saveAddress(customer, addressForm);
        redirectAttributes.addFlashAttribute("successMessage", "Endereço cadastrado para entrega.");
        return "redirect:/checkout";
    }

    @PostMapping("/checkout/finalizar")
    public String placeOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Customer customer = customerService.findByEmail(authentication.getName());
        if (bindingResult.hasErrors()) {
            Cart cart = cartService.getOrCreateCart(customer, null);
            model.addAttribute("cart", cart);
            model.addAttribute("addresses", customerService.findAddresses(customer));
            model.addAttribute("addressForm", new AddressForm());
            model.addAttribute("errorMessage", "Confira os dados selecionados para finalizar o pedido.");
            return "checkout/index";
        }

        try {
            CustomerOrder order = orderService.placeOrder(customer, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Pedido " + order.getOrderNumber() + " registrado com sucesso!");
            return "redirect:/pedidos/" + order.getOrderNumber();
        } catch (InsufficientStockException | InvalidOperationException ex) {
            Cart cart = cartService.getOrCreateCart(customer, null);
            model.addAttribute("cart", cart);
            model.addAttribute("addresses", customerService.findAddresses(customer));
            model.addAttribute("addressForm", new AddressForm());
            model.addAttribute("errorMessage", ex.getMessage());
            return "checkout/index";
        }
    }

    @GetMapping("/pedidos/{orderNumber}")
    public String orderConfirmation(@PathVariable String orderNumber,
                                    Authentication authentication,
                                    Model model) {
        Customer customer = customerService.findByEmail(authentication.getName());
        CustomerOrder order = orderService.findCustomerOrder(orderNumber, customer);
        model.addAttribute("order", order);

        Payment payment = order.getPayment();
        if (payment != null && payment.getMethod() == PaymentMethod.PIX && payment.getPixCopyPasteCode() != null) {
            String qrDataUri = pixQrService.generateQrCodeBase64DataUri(payment.getPixCopyPasteCode(), 240);
            model.addAttribute("pixQrDataUri", qrDataUri);
        }
        return "checkout/confirmation";
    }

    @PostMapping("/pedidos/{orderNumber}/simular-pix")
    public String simulatePix(@PathVariable String orderNumber,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        Customer customer = customerService.findByEmail(authentication.getName());
        orderService.simulatePixConfirmation(orderNumber, customer);
        redirectAttributes.addFlashAttribute("successMessage",
                "Pagamento via PIX confirmado com sucesso!");
        return "redirect:/pedidos/" + orderNumber;
    }
}
