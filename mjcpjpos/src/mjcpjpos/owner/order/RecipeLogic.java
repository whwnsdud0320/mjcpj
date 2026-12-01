package mjcpjpos.owner.order;

import java.util.List;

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

        int savedCount = 0;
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

            if (!ingredientName.isEmpty() && recipeDB.insertRecipeItem(menuId, ingredientName, useAmount)) {
                savedCount++;
            }
        }

        return savedCount > 0;
    }

    // DB에서 모든 레시피 이름 목록을 불러와 반환한다
    public List<String> loadRecipeNames() {
        return recipeDB.getAllRecipeNames();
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