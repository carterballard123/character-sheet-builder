package com.carterballard.charactersheetbuilder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CharacterSheetBuilderApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(CharacterSheetBuilderApplication.class);
		// Added here, not as a bean: @SpringBootTest does not call main, so tests skip this
		// check and use their own container's settings instead.
		application.addInitializers(new RequiredDatabaseSettings());
		application.run(args);
	}

}
