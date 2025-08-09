const fs = require('fs');
const path = require('path');
const { PDFDocument } = require('pdf-lib');
const { parse } = require('@vue/compiler-sfc');

async function convertToPdf(inputPath, outputPath) {
  const pdfDoc = await PDFDocument.create();
  
  // 处理单个文件（Vue/JS/TS）
  const processFile = async (filePath) => {
    const content = fs.readFileSync(filePath, 'utf-8');
    const ext = path.extname(filePath);
    const page = pdfDoc.addPage([595, 842]); // A4尺寸

    // 添加文件名标题
    page.drawText(`File: ${filePath}`, { x: 50, y: 800, size: 12, color: rgb(0, 0, 0) });

    // 根据文件类型处理内容
    if (ext === '.vue') {
      const { descriptor } = parse(content);
      if (descriptor.scriptSetup) {
        page.drawText('<script setup>', { x: 50, y: 780, size: 10, color: rgb(0, 0.5, 0) });
        page.drawText(descriptor.scriptSetup.content, { x: 50, y: 760, size: 8 });
      }
      // 处理 template 和 style...
    } else { // JS/TS 文件
      page.drawText(content, { x: 50, y: 750, size: 8 });
    }
  };

  // 批量处理文件
  const files = fs.readdirSync(inputPath)
    .filter(f => ['.vue', '.js', '.ts'].includes(path.extname(f)))
    .map(f => path.join(inputPath, f));

  for (const file of files) {
    await processFile(file);
  }

  // 保存PDF
  const pdfBytes = await pdfDoc.save();
  fs.writeFileSync(outputPath, pdfBytes);
}

// 用法示例
convertToPdf('./src/components', './components.pdf');