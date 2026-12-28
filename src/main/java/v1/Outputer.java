package v1;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.util.List;

public class Outputer {

	BufferedWriter writer;

	Outputer(String filename) {
		this.writer = openFile(filename);
	}

	private BufferedWriter openFile(String filename) {
		BufferedWriter writer = null;
		// Produce the output in the same encoding as the input file
		// (detected with ICU4J and stored in Main.charset).
		if (filename == null) {
			// default: standard output
			try {
				return new BufferedWriter(new OutputStreamWriter(System.out,
						Main.charset));
			} catch (UnsupportedEncodingException e) {
				return new BufferedWriter(new OutputStreamWriter(System.out));
			}
		}

		try {
			writer = new BufferedWriter(new OutputStreamWriter(
					new FileOutputStream(filename), Main.charset));
		} catch (IOException e) {
			// System.err.print(filename + " cannot be created.");
			// エラーを書き込めないので直接標準エラーへ
			System.err.print(Main.language == Main.Language.JP ? "出力ファイル"
					+ filename + "が作成できません．" : "Cannot create output file "
					+ filename);
			System.exit(1);
		}
		return writer;
	}

	private void writeBom() throws IOException {
		if (Main.bom)
			writer.write('\uFEFF');
	}

	void outputResult(List<Testcase> testSet, InputFileData inputfiledata,
			int randomSeed, String modelFile, String seedFile,
			String outputFile, int strength, int numOfIterations) {
		try {
			String firstline = "#SUCCESS" + "," + randomSeed + "," + "i" + ","
					+ (modelFile == null ? "" : modelFile) + "," + "s" + ","
					+ (seedFile == null ? "" : seedFile) + "," + "o" + ","
					+ (outputFile == null ? "" : outputFile) + "," + "c" + ","
					+ (strength < 0 ? "all" : strength) + "," + "random" + ","
					+ randomSeed + "," + "repeat" + "," + numOfIterations
					+ "\n";
			writeBom();
			this.writer.write(firstline);

			for (int i = 0; i < inputfiledata.parameterList.size(); i++) {
				if (i > 0)
					writer.write(",");
				writer.write(inputfiledata.parameterList.get(i).name);
			}
			writer.write("\n");

			for (Testcase test : testSet)
				test.print(writer, inputfiledata);

			// close
			this.writer.close();
		} catch (IOException e) {
			System.err.print("Cannot write the file");
		}
	}

	// 全網羅用
	public void outputResult(List<Testcase> testSet,
			InputFileData inputfiledata, String modelFile, String outputFile) {
		// TODO Auto-generated method stub
		try {
			String firstline = "#SUCCESS" + "," + 0 + "," + "i" + ","
					+ (modelFile == null ? "" : modelFile) + "," + "s" + ","
					+ "," + "o" + "," + (outputFile == null ? "" : outputFile)
					+ "," + "c" + "," + "all" + "," + "random" + "," + 0 + ","
					+ "repeat" + "," + 1 + "\n";
			writeBom();
			this.writer.write(firstline);

			for (int i = 0; i < inputfiledata.parameterList.size(); i++) {
				if (i > 0)
					writer.write(",");
				writer.write(inputfiledata.parameterList.get(i).name);
			}
			writer.write("\n");

			for (Testcase test : testSet)
				test.print(writer, inputfiledata);

			// close
			this.writer.close();
		} catch (IOException e) {
			System.err.print("Cannot write the file");
		}
	}
}
