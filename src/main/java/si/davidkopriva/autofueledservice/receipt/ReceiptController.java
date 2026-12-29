package si.davidkopriva.autofueledservice.receipt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import si.davidkopriva.autofueledservice.receipt.entity.ReceiptOcrResponseDto;

@RestController
@RequestMapping("/api/receipt")
public class ReceiptController {

  private final ReceiptOcrService receiptOcrService;

  @Autowired
  public ReceiptController(ReceiptOcrService receiptOcrService) {
    this.receiptOcrService = receiptOcrService;
  }

  @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ReceiptOcrResponseDto> parseReceipt(
      @RequestPart("file") MultipartFile file) {
    return ResponseEntity.ok(receiptOcrService.parseReceipt(file));
  }
}
