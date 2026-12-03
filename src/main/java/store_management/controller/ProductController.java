
package store_management.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.ProductForm;
import store_management.entity.Product;
import store_management.service.ProductService;

// 商品情報の画面表示・登録・編集を管理するController
@Controller
public class ProductController {

	// 商品情報を取得・操作するService
	private final ProductService productService;

	// ProductServiceをDIする
	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	// 商品一覧画面を表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/products")
	public String showProductList(Model model) {

		// すべての商品情報を取得する
		List<Product> productList = productService.getAll();

		// 画面に商品一覧を渡す
		model.addAttribute("productList", productList);

		return "product/product-list";
	}

	// 商品登録画面を表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/products/add")
	public String showProductForm(Model model) {

		// 商品登録画面で使用するFormを用意する
		model.addAttribute("productForm", new ProductForm());

		return "product/product-form";
	}

	// 商品編集画面を表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/products/edit/{id}")
	public String showProductEditForm(
			@PathVariable Long id,
			Model model) {

		// 編集対象の商品情報を取得する
		Product product = productService.getById(id);

		// 取得した商品情報をFormに設定する
		ProductForm productForm = new ProductForm();
		productForm.setName(product.getName());
		productForm.setPrice(product.getPrice());

		// 商品IDとFormを画面に渡す
		model.addAttribute("productId", id);
		model.addAttribute("productForm", productForm);

		return "product/product-edit";
	}

	// 商品を登録する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/products/add")
	public String registerProduct(
			@ModelAttribute ProductForm productForm,
			RedirectAttributes redirectAttributes) {

		// 商品情報を登録する
		productService.register(
				productForm.getName(),
				productForm.getPrice());

		// 登録完了メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "商品を登録しました");

		return "redirect:/products";
	}

	// 商品情報を更新する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/products/update")
	public String updateProduct(
			@RequestParam Long id,
			@ModelAttribute ProductForm productForm,
			RedirectAttributes redirectAttributes) {

		// 商品情報を更新する
		productService.update(
				id,
				productForm.getName(),
				productForm.getPrice());

		// 更新完了メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "商品情報を更新しました");

		return "redirect:/products";
	}

	// 商品の販売を停止する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/products/inactive/{id}")
	public String inactiveProduct(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		// 商品の販売を停止する
		productService.inactive(id);

		// 完了メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "商品の販売を停止しました");

		return "redirect:/products";
	}

	// 商品の販売を再開する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/products/active/{id}")
	public String activeProduct(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		// 商品の販売を再開する
		productService.active(id);

		// 完了メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "商品の販売を再開しました");

		return "redirect:/products";
	}

}
