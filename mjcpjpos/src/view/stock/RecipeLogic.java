package view.stock;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.RecipeDB;

public class RecipeLogic {
    private final TextSettings ts = new TextSettings();
    private final RecipeDB recipeDB = new RecipeDB();

    // 메뉴명·가격·카테고리·재료 목록을 받아 레시피를 DB에 저장하고 성공 여부를 반환한다
    public boolean saveRecipe(String menuName, int price, String category, List<String> rawIngredients) {
        if (menuName == null || menuName.isBlank() || rawIngredients == null || rawIngredients.isEmpty()) {
            return false;
        }

        int menuId = recipeDB.getOrCreateMenuId(menuName.trim(), price, category);
        if (menuId <= 0) {
            return false;
        }

        return saveRecipeItems(menuId, rawIngredients);
    }

    // 기존 MENU 테이블에 등록된 메뉴명과 재료 목록을 받아 레시피를 DB에 저장하고 성공 여부를 반환한다
    public boolean saveRecipe(String menuName, List<String> rawIngredients) {
        if (menuName == null || menuName.isBlank() || rawIngredients == null || rawIngredients.isEmpty()) {
            return false;
        }

        int menuId = recipeDB.findMenuIdByName(menuName.trim());
        if (menuId <= 0) {
            return false;
        }

        return saveRecipeItems(menuId, rawIngredients);
    }

    // MENU_ID에 해당하는 재료 목록을 파싱하여 하나의 트랜잭션으로 RECIPE 테이블에 저장한다
    private boolean saveRecipeItems(int menuId, List<String> rawIngredients) {
        Map<String, Double> parsed = new LinkedHashMap<>();
        for (String raw : rawIngredients) {
            if (raw == null || raw.isBlank()) {
                continue;
            }

            // 입력 예시: "서울우유 1L:2" 또는 "서울우유 1L, 0.5" 또는 "서울우유 1L 2"
            String ingredientName;
            double useAmount = 1.0;

            String[] parts = raw.split("[: ,]+");
            if (parts.length >= 2) {
                try {
                    useAmount = Double.parseDouble(parts[parts.length - 1].trim());
                    int lastSepIdx = Math.max(raw.lastIndexOf(':'), Math.max(raw.lastIndexOf(','), raw.lastIndexOf(' ')));
                    ingredientName = raw.substring(0, lastSepIdx).trim();
                } catch (NumberFormatException e) {
                    ingredientName = raw.trim();
                }
            } else {
                ingredientName = raw.trim();
            }

            if (ingredientName.isEmpty() || useAmount <= 0 || parsed.containsKey(ingredientName)) {
                return false;
            }
            parsed.put(ingredientName, useAmount);
        }

        if (parsed.isEmpty()) {
            return false;
        }
        return recipeDB.insertRecipeItems(menuId, parsed);
    }

    // DB에서 모든 레시피 이름 목록을 불러와 반환한다
    public List<String> loadRecipeNames() {
        return recipeDB.getAllRecipeNames();
    }

    // MENU 테이블에 등록된 메뉴 중 RECIPE 테이블에 없는 메뉴명 목록을 불러와 반환한다
    public List<String> loadUnregisteredMenuNames() {
        return recipeDB.getUnregisteredRecipeMenuNames();
    }

    // STOCK 테이블에 등록된 물품명과 단위(UNIT) 매핑을 불러와 반환한다
    public Map<String, String> loadStockItemUnits() {
        return recipeDB.getStockItemUnits();
    }

    // 전달된 레시피 이름 목록에 해당하는 레시피를 DB에서 삭제하고 성공 여부를 반환한다
    public boolean deleteRecipes(List<String> recipeNames) {
        return recipeDB.deleteRecipesByNames(recipeNames);
    }

    // 텍스트 설정 객체를 반환한다
    public TextSettings getTs() {
        return ts;
    }
}