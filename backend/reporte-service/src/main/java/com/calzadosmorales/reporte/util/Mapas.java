package com.calzadosmorales.reporte.util;

import java.util.List;
import java.util.Map;

public final class Mapas {

	private Mapas() {
	}

	public static String str(Map<String, Object> m, String key) {
		Object v = m != null ? m.get(key) : null;
		return v == null ? null : String.valueOf(v);
	}

	public static String strDef(Map<String, Object> m, String key, String defecto) {
		String s = str(m, key);
		return (s == null || s.isBlank()) ? defecto : s;
	}

	public static double dbl(Map<String, Object> m, String key) {
		try {
			Object v = m != null ? m.get(key) : null;
			return v == null ? 0 : Double.parseDouble(String.valueOf(v));
		} catch (Exception e) {
			return 0;
		}
	}

	public static int ent(Map<String, Object> m, String key) {
		try {
			Object v = m != null ? m.get(key) : null;
			return v == null ? 0 : Integer.parseInt(String.valueOf(v));
		} catch (Exception e) {
			return 0;
		}
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> mapa(Object o) {
		return o instanceof Map ? (Map<String, Object>) o : Map.of();
	}

	@SuppressWarnings("unchecked")
	public static List<Object> lista(Object o) {
		return o instanceof List ? (List<Object>) o : List.of();
	}
}