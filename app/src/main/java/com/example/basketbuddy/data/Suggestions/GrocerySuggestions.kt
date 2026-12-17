package com.example.basketbuddy.data.suggestions

// Provides common grocery and household item suggestions
object GrocerySuggestions {

    // Store commonly purchased grocery and household items
    private val groceryItems = listOf(

        // Dairy and refrigerated products
        "Milk",
        "Whole Milk",
        "Skim Milk",
        "Almond Milk",
        "Oat Milk",
        "Soy Milk",
        "Chocolate Milk",
        "Butter",
        "Margarine",
        "Eggs",
        "Cheese",
        "Cheddar Cheese",
        "Mozzarella Cheese",
        "American Cheese",
        "Parmesan Cheese",
        "Cream Cheese",
        "Cottage Cheese",
        "Yogurt",
        "Greek Yogurt",
        "Sour Cream",
        "Heavy Cream",
        "Half and Half",
        "Coffee Creamer",

        // Bread and bakery products
        "Bread",
        "White Bread",
        "Whole Wheat Bread",
        "Sourdough Bread",
        "Rye Bread",
        "French Bread",
        "Hamburger Buns",
        "Hot Dog Buns",
        "Bagels",
        "English Muffins",
        "Muffins",
        "Croissants",
        "Tortillas",
        "Biscuits",
        "Bread Rolls",

        // Fruits
        "Apples",
        "Bananas",
        "Oranges",
        "Grapes",
        "Strawberries",
        "Blueberries",
        "Raspberries",
        "Blackberries",
        "Pineapple",
        "Watermelon",
        "Cantaloupe",
        "Honeydew",
        "Peaches",
        "Pears",
        "Plums",
        "Mangoes",
        "Lemons",
        "Limes",
        "Avocados",
        "Cherries",
        "Kiwi",
        "Grapefruit",

        // Vegetables
        "Lettuce",
        "Spinach",
        "Kale",
        "Cabbage",
        "Carrots",
        "Potatoes",
        "Sweet Potatoes",
        "Onions",
        "Red Onions",
        "Green Onions",
        "Garlic",
        "Tomatoes",
        "Cherry Tomatoes",
        "Cucumbers",
        "Broccoli",
        "Cauliflower",
        "Bell Peppers",
        "Jalapenos",
        "Celery",
        "Corn",
        "Green Beans",
        "Peas",
        "Mushrooms",
        "Zucchini",
        "Squash",
        "Asparagus",

        // Meat and poultry
        "Chicken",
        "Chicken Breast",
        "Chicken Thighs",
        "Chicken Wings",
        "Ground Chicken",
        "Ground Beef",
        "Beef",
        "Steak",
        "Pork Chops",
        "Pork Tenderloin",
        "Bacon",
        "Sausage",
        "Breakfast Sausage",
        "Turkey",
        "Ground Turkey",
        "Ham",
        "Deli Meat",
        "Hot Dogs",
        "Pepperoni",
        "Salami",

        // Seafood
        "Salmon",
        "Shrimp",
        "Tuna",
        "Tilapia",
        "Cod",
        "Catfish",
        "Crab",
        "Lobster",
        "Fish Sticks",

        // Breakfast products
        "Cereal",
        "Oatmeal",
        "Granola",
        "Granola Bars",
        "Pancake Mix",
        "Waffle Mix",
        "Maple Syrup",
        "Grits",
        "Breakfast Bars",

        // Rice, pasta, and grains
        "Rice",
        "White Rice",
        "Brown Rice",
        "Jasmine Rice",
        "Basmati Rice",
        "Pasta",
        "Spaghetti",
        "Macaroni",
        "Penne",
        "Fettuccine",
        "Egg Noodles",
        "Ramen",
        "Quinoa",
        "Couscous",
        "Bread Crumbs",

        // Canned and packaged foods
        "Canned Corn",
        "Canned Peas",
        "Canned Green Beans",
        "Canned Tomatoes",
        "Canned Tuna",
        "Canned Chicken",
        "Black Beans",
        "Kidney Beans",
        "Pinto Beans",
        "Chickpeas",
        "Baked Beans",
        "Refried Beans",
        "Soup",
        "Tomato Soup",
        "Chicken Noodle Soup",
        "Chicken Broth",
        "Beef Broth",
        "Vegetable Broth",
        "Tomato Sauce",
        "Tomato Paste",
        "Pasta Sauce",
        "Macaroni and Cheese",

        // Baking ingredients
        "Flour",
        "All Purpose Flour",
        "Sugar",
        "Brown Sugar",
        "Powdered Sugar",
        "Baking Soda",
        "Baking Powder",
        "Yeast",
        "Vanilla Extract",
        "Chocolate Chips",
        "Cocoa Powder",
        "Cornstarch",
        "Cake Mix",
        "Brownie Mix",
        "Cookie Mix",

        // Cooking ingredients and seasonings
        "Salt",
        "Black Pepper",
        "Garlic Powder",
        "Onion Powder",
        "Paprika",
        "Cinnamon",
        "Oregano",
        "Basil",
        "Parsley",
        "Cumin",
        "Chili Powder",
        "Italian Seasoning",
        "Taco Seasoning",
        "Olive Oil",
        "Vegetable Oil",
        "Canola Oil",
        "Cooking Spray",
        "Vinegar",

        // Condiments and spreads
        "Ketchup",
        "Mustard",
        "Mayonnaise",
        "Ranch Dressing",
        "Salad Dressing",
        "Barbecue Sauce",
        "Hot Sauce",
        "Soy Sauce",
        "Salsa",
        "Peanut Butter",
        "Almond Butter",
        "Jelly",
        "Jam",
        "Honey",
        "Pickles",
        "Relish",

        // Snacks
        "Chips",
        "Potato Chips",
        "Tortilla Chips",
        "Crackers",
        "Pretzels",
        "Popcorn",
        "Cookies",
        "Chocolate",
        "Candy",
        "Fruit Snacks",
        "Trail Mix",
        "Almonds",
        "Peanuts",
        "Cashews",
        "Mixed Nuts",
        "Beef Jerky",
        "Protein Bars",

        // Frozen foods
        "Frozen Pizza",
        "Frozen Vegetables",
        "Frozen Fruit",
        "Frozen Chicken",
        "Chicken Nuggets",
        "French Fries",
        "Frozen Waffles",
        "Frozen Burritos",
        "Frozen Meals",
        "Ice Cream",
        "Popsicles",

        // Beverages
        "Water",
        "Bottled Water",
        "Sparkling Water",
        "Coffee",
        "Coffee Beans",
        "Ground Coffee",
        "Tea",
        "Green Tea",
        "Orange Juice",
        "Apple Juice",
        "Cranberry Juice",
        "Grape Juice",
        "Lemonade",
        "Soda",
        "Sports Drinks",
        "Energy Drinks",
        "Hot Chocolate",

        // Household supplies
        "Paper Towels",
        "Toilet Paper",
        "Tissues",
        "Napkins",
        "Trash Bags",
        "Dish Soap",
        "Dishwasher Detergent",
        "Laundry Detergent",
        "Fabric Softener",
        "Dryer Sheets",
        "Hand Soap",
        "Sponges",
        "Disinfecting Wipes",
        "All Purpose Cleaner",
        "Glass Cleaner",
        "Aluminum Foil",
        "Plastic Wrap",
        "Parchment Paper",
        "Food Storage Bags",

        // Personal care products
        "Toothpaste",
        "Toothbrush",
        "Mouthwash",
        "Dental Floss",
        "Shampoo",
        "Conditioner",
        "Body Wash",
        "Deodorant",
        "Lotion",
        "Razors",
        "Shaving Cream",

        // Pet supplies
        "Dog Food",
        "Cat Food",
        "Dog Treats",
        "Cat Treats",
        "Cat Litter"

    ).distinct().sorted()

    // Retrieve matching grocery suggestions
    fun getSuggestions(
        query: String,
        limit: Int = 5
    ): List<String> {

        // Remove unnecessary spaces from the search input
        val searchQuery = query.trim()

        // Prevent suggestions from appearing for empty input
        if (searchQuery.isBlank() || limit <= 0) {

            return emptyList()
        }

        // Prioritize items that begin with the entered text
        val prefixMatches = groceryItems.filter { item ->

            item.startsWith(
                searchQuery,
                ignoreCase = true
            ) && !item.equals(
                searchQuery,
                ignoreCase = true
            )
        }

        // Retrieve additional items containing the entered text
        val partialMatches = groceryItems.filter { item ->

            item.contains(
                searchQuery,
                ignoreCase = true
            ) && !item.startsWith(
                searchQuery,
                ignoreCase = true
            )
        }

        // Combine matching items and limit the displayed results
        return (prefixMatches + partialMatches)
            .distinct()
            .take(limit)
    }
}