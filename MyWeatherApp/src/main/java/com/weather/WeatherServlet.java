package com.weather;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.Scanner;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;


@WebServlet("/WeatherServlet")
public class WeatherServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String apiKey = "e0a191f85e57ca9cfb2d9e288938c487";
		String city = request.getParameter("city");
		
		String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
		
		String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + apiKey;
		
		try {
			// api integration
			URL url = URI.create(apiUrl).toURL();
			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			
			// reading data from network
			InputStream inputStream = connection.getInputStream();
			InputStreamReader reader = new InputStreamReader(inputStream);
			
			// storing data
			StringBuilder responseContent = new StringBuilder();
			
			// taking input 
			Scanner sc = new Scanner(reader);
			while(sc.hasNextLine()) {
				responseContent.append(sc.nextLine());
			}
			sc.close();
			
			// parsing data into Json.
			Gson gson = new Gson();
			JsonObject jsonObj = gson.fromJson(responseContent.toString(), JsonObject.class);
			
			// date and time
			long dateTimeStamp = jsonObj.get("dt").getAsLong() * 1000;
			String date = new Date(dateTimeStamp).toString();
//			System.out.println(date);
			
			// temperature
			double temperatureKelvin = jsonObj.getAsJsonObject("main").get("temp").getAsDouble();
			double temperatureCelsius = Math.round(temperatureKelvin - 273.15);
			
			// humidity
			int humidity = jsonObj.getAsJsonObject("main").get("humidity").getAsInt();
			
			// wind speed
			double windSpeed = jsonObj.getAsJsonObject("wind").get("speed").getAsDouble();
			
			// weather conditions
			String weatherCondition = jsonObj.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
			
			// set data as request attribute
			request.setAttribute("date", date);
			request.setAttribute("city", city);
			request.setAttribute("temperature", temperatureCelsius);
			request.setAttribute("humidity", humidity);
			request.setAttribute("windSpeed", windSpeed);
			request.setAttribute("weatherCondition", weatherCondition);
			
			connection.disconnect();
			
		} catch(IOException e) {
			e.printStackTrace();
		}
		
		RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
		rd.forward(request, response);
		
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}
