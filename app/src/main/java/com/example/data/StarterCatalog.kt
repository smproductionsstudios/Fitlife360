package com.example.data

object StarterCatalog {
    val workouts: List<Workout> = listOf(
        Workout(
            id = "wk_beginner_fullbody",
            title = "Beginner Full-Body Ignition",
            category = "Beginner",
            environment = "Home",
            difficulty = "Beginner",
            durationMinutes = 25,
            estimatedCalories = 180,
            description = "A joint-friendly bodyweight session designed to build confidence, core stability, and everyday movement quality with zero equipment.",
            instructions = listOf(
                "Warm up for 3 minutes: shoulder circles, gentle march, and hip hinges.",
                "Bodyweight Squats: 3 sets x 10 reps (sit back smoothly, chest tall).",
                "Incline or Wall Push-Ups: 3 sets x 8 reps (keep core braced).",
                "Glute Bridges: 3 sets x 12 reps (pause 1 second at the top).",
                "Bird-Dog Hold: 2 sets x 8 reps per side for core control.",
                "Cool down with 3 minutes of slow breathing and hamstring stretches."
            ),
            equipment = "Mat optional (No equipment)",
            beginnerFriendly = true,
            featured = true,
            premiumOnly = false,
            imageKey = "hero"
        ),
        Workout(
            id = "wk_strength_foundation",
            title = "Dumbbell Strength Builder",
            category = "Strength",
            environment = "Both",
            difficulty = "Intermediate",
            durationMinutes = 40,
            estimatedCalories = 290,
            description = "Progressive compound resistance session targeting legs, back, chest, and shoulders for sustainable strength gains.",
            instructions = listOf(
                "Warm up: 5 minutes dynamic mobility (arm swings, lunges, cat-cow).",
                "Goblet Squats: 4 sets x 10 reps, rest 60 seconds.",
                "Dumbbell Romanian Deadlifts: 4 sets x 10 reps, hinge from the hips.",
                "Single-Arm Dumbbell Rows: 3 sets x 12 reps per side.",
                "Overhead Dumbbell Press: 3 sets x 10 reps.",
                "Forearm Plank: 3 sets x 35 seconds with steady breathing."
            ),
            equipment = "Pair of dumbbells",
            beginnerFriendly = false,
            featured = true,
            premiumOnly = false,
            imageKey = "strength"
        ),
        Workout(
            id = "wk_cardio_promenade",
            title = "Energize Cardio Intervals",
            category = "Cardio",
            environment = "Home",
            difficulty = "Intermediate",
            durationMinutes = 30,
            estimatedCalories = 320,
            description = "Boost heart health and stamina with sustainable low-impact or brisk outdoor intervals you can pace yourself.",
            instructions = listOf(
                "Easy walk or light jog warm-up for 5 minutes.",
                "Repeat 8 rounds: 45 seconds brisk pace (or high knees / step jacks), 75 seconds easy recovery.",
                "Keep breathing rhythmic — you should be challenged, never dizzy.",
                "Optional low-impact swap: brisk stair stepping or marching punches.",
                "Cool down for 5 minutes of slow walking and calf stretches."
            ),
            equipment = "Running shoes",
            beginnerFriendly = true,
            featured = true,
            premiumOnly = false,
            imageKey = "cardio"
        ),
        Workout(
            id = "wk_weight_loss_metabolic",
            title = "Sustainable Burn Circuit",
            category = "Weight Loss",
            environment = "Both",
            difficulty = "Beginner",
            durationMinutes = 35,
            estimatedCalories = 270,
            description = "Balanced full-body circuit combining light resistance and steady cardio movements to support long-term energy balance without extreme fatigue.",
            instructions = listOf(
                "Dynamic warm-up: 4 minutes torso twists, squats, and arm circles.",
                "Station 1 — Step-Back Lunges: 40s work, 20s rest.",
                "Station 2 — Push-Ups (knees or full): 40s work, 20s rest.",
                "Station 3 — Fast Feet or March: 40s work, 20s rest.",
                "Station 4 — Dead Bugs: 40s work, 20s rest.",
                "Complete 4 circuits with 90s water break between rounds."
            ),
            equipment = "Bodyweight or light dumbbells",
            beginnerFriendly = true,
            featured = false,
            premiumOnly = false,
            imageKey = "hero"
        ),
        Workout(
            id = "wk_muscle_hypertrophy",
            title = "Gym Upper & Lower Hypertrophy",
            category = "Muscle Building",
            environment = "Gym",
            difficulty = "Advanced",
            durationMinutes = 55,
            estimatedCalories = 390,
            description = "Structured gym hypertrophy template pairing controlled tempo sets with balanced push, pull, and hinge volume.",
            instructions = listOf(
                "Warm up with 5 minutes rowing or incline treadmill plus light band pull-aparts.",
                "Barbell or Machine Squat: 4 sets x 8–10 reps (3s lowering phase).",
                "Bench Press or Chest Press Machine: 4 sets x 8–10 reps.",
                "Lat Pulldown: 3 sets x 10–12 reps.",
                "Seated Cable Row: 3 sets x 12 reps.",
                "Lateral Raises & Hammer Curls superset: 3 sets x 12–15 reps."
            ),
            equipment = "Gym machines, barbell, dumbbells",
            beginnerFriendly = false,
            featured = false,
            premiumOnly = true,
            imageKey = "strength"
        ),
        Workout(
            id = "wk_flexibility_restore",
            title = "Mobility & Core Recovery Flow",
            category = "Flexibility",
            environment = "Home",
            difficulty = "Beginner",
            durationMinutes = 20,
            estimatedCalories = 85,
            description = "Unwind tight hips, shoulders, and lower back while improving posture and recovery quality after training or desk work.",
            instructions = listOf(
                "Child's Pose breathing: 60 seconds, focus on long exhales.",
                "Cat-Cow spinal waves: 12 slow repetitions.",
                "World's Greatest Stretch: 5 reps per side.",
                "90/90 Hip Switches: 8 controlled reps.",
                "Supine Spinal Twist: 45 seconds per side.",
                "Seated Forward Fold with soft knees: 60 seconds."
            ),
            equipment = "Yoga mat",
            beginnerFriendly = true,
            featured = false,
            premiumOnly = false,
            imageKey = "cardio"
        )
    )

    val meals: List<Meal> = listOf(
        Meal(
            id = "ml_sa_power_bowl",
            title = "Chakalaka Chicken & Sugar Bean Bowl",
            mealType = "Lunch",
            description = "High-protein, fibre-rich South African power bowl using everyday affordable supermarket ingredients.",
            ingredients = listOf(
                "150g grilled lemon-herb chicken breast",
                "1/2 cup cooked sugar beans (tinned, rinsed)",
                "1 cup sauteed morogo or spinach with onion",
                "100g roasted sweet potato wedges",
                "2 tbsp mild homemade chakalaka",
                "1/4 ripe avocado"
            ),
            portionSize = "1 generous bowl (~480g)",
            preparation = listOf(
                "Season chicken with lemon juice, garlic, paprika, and black pepper; grill 5–6 mins per side.",
                "Roast cubed sweet potato with 1 tsp olive oil at 200°C for 20 minutes.",
                "Lightly saute sliced onion and washed spinach or morogo until just wilted.",
                "Assemble warm beans, sweet potato, greens, sliced chicken, chakalaka, and avocado."
            ),
            calories = 520,
            proteinG = 42,
            carbsG = 48,
            fatsG = 16,
            estimatedCostZar = 42.0,
            dietaryTags = listOf("High Protein", "Halal", "Dairy-Free", "Gluten-Free", "Budget SA"),
            allergens = emptyList(),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        ),
        Meal(
            id = "ml_oats_pb_banana",
            title = "Power Oats with Peanut Butter & Banana",
            mealType = "Breakfast",
            description = "Hearty morning oats delivering slow-release energy for training and busy mornings under R20 per serving.",
            ingredients = listOf(
                "60g rolled oats (Jungle Oats or store brand)",
                "250ml water or low-fat milk (or soy milk)",
                "1 medium ripe banana, sliced",
                "1 tbsp natural peanut butter",
                "Pinch of cinnamon"
            ),
            portionSize = "1 warm bowl (~380g)",
            preparation = listOf(
                "Simmer oats and liquid on medium heat for 4–5 minutes until creamy.",
                "Stir in cinnamon and remove from heat.",
                "Top with sliced banana and a spoonful of peanut butter."
            ),
            calories = 410,
            proteinG = 14,
            carbsG = 58,
            fatsG = 13,
            estimatedCostZar = 16.5,
            dietaryTags = listOf("Balanced", "Vegetarian", "Budget SA"),
            allergens = listOf("Peanuts", "Dairy"),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        ),
        Meal(
            id = "ml_pilchard_pap_relish",
            title = "Pilchard Tomato Stew & Brown Maize Meal",
            mealType = "Dinner",
            description = "Omega-3 packed classic South African supper paired with whole-grain maize meal and crisp tomato-onion relish.",
            ingredients = listOf(
                "1/2 tin pilchards in tomato sauce (150g)",
                "1 cup cooked whole-grain or brown pap",
                "1 medium tomato, diced",
                "1/2 onion, finely chopped",
                "1 cup steamed cabbage or broccoli"
            ),
            portionSize = "1 plate (~450g)",
            preparation = listOf(
                "Saute onion in a light mist of oil until golden, add diced tomato and simmer 5 mins.",
                "Gently fold in pilchards with sauce and warm through without breaking fillets.",
                "Serve beside a controlled portion of warm pap and lightly steamed cabbage."
            ),
            calories = 465,
            proteinG = 31,
            carbsG = 52,
            fatsG = 13,
            estimatedCostZar = 28.0,
            dietaryTags = listOf("High Protein", "Dairy-Free", "Gluten-Free", "Budget SA"),
            allergens = listOf("Fish"),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        ),
        Meal(
            id = "ml_egg_avocado_toast",
            title = "Scrambled Eggs, Tomato & Whole-Wheat Toast",
            mealType = "Breakfast",
            description = "Quick, protein-rich savoury breakfast ideal after a morning walk or strength session.",
            ingredients = listOf(
                "2 large eggs",
                "2 slices brown whole-wheat toast",
                "1/2 cup chopped tomato & fresh parsley",
                "1/4 avocado mashed with lemon",
                "Pinch of black pepper"
            ),
            portionSize = "2 slices (~290g)",
            preparation = listOf(
                "Whisk eggs with a pinch of pepper and gently scramble over low heat.",
                "Toast whole-wheat bread and spread mashed avocado.",
                "Top with soft eggs and fresh chopped tomato."
            ),
            calories = 395,
            proteinG = 21,
            carbsG = 34,
            fatsG = 18,
            estimatedCostZar = 24.0,
            dietaryTags = listOf("High Protein", "Vegetarian", "Balanced", "Budget SA"),
            allergens = listOf("Eggs", "Gluten"),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        ),
        Meal(
            id = "ml_lentil_veg_curry",
            title = "Plant-Based Red Lentil & Spinach Dhal",
            mealType = "Dinner",
            description = "Budget-friendly plant protein meal rich in iron, fibre, and warm South African spices.",
            ingredients = listOf(
                "1 cup cooked brown or red lentils",
                "1 cup fresh spinach",
                "1/2 tin chopped tomatoes",
                "1 tsp curry powder, garlic & ginger",
                "1/2 cup cooked brown rice"
            ),
            portionSize = "1 bowl (~430g)",
            preparation = listOf(
                "Toast curry powder, garlic, and ginger for 30 seconds in a non-stick pot.",
                "Add chopped tomatoes and cooked lentils; simmer 10 minutes.",
                "Stir in spinach until vibrant green and serve over brown rice."
            ),
            calories = 430,
            proteinG = 20,
            carbsG = 72,
            fatsG = 5,
            estimatedCostZar = 25.0,
            dietaryTags = listOf("Vegan", "Vegetarian", "Dairy-Free", "Gluten-Free", "Budget SA"),
            allergens = emptyList(),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        ),
        Meal(
            id = "ml_cottage_fruit_snack",
            title = "Yoghurt, Apple & Roasted Seeds Pot",
            mealType = "Snack",
            description = "Balanced afternoon snack that keeps energy steady between lunch and dinner.",
            ingredients = listOf(
                "150g plain low-fat yoghurt",
                "1 crisp apple, diced",
                "1 tbsp sunflower or pumpkin seeds",
                "Dash of cinnamon"
            ),
            portionSize = "1 snack bowl (~260g)",
            preparation = listOf(
                "Spoon plain yoghurt into a chilled bowl.",
                "Top with diced apple, seeds, and cinnamon."
            ),
            calories = 225,
            proteinG = 11,
            carbsG = 27,
            fatsG = 8,
            estimatedCostZar = 19.0,
            dietaryTags = listOf("Vegetarian", "Balanced", "Gluten-Free", "Budget SA"),
            allergens = listOf("Dairy"),
            saAffordable = true,
            premiumOnly = false,
            imageKey = "nutrition"
        )
    )

    val membershipPlans: List<MembershipPlan> = listOf(
        MembershipPlan(
            id = "plan_free",
            name = "FITLIFE Free",
            tier = "FREE",
            monthlyPriceZar = 0.0,
            annualPriceZar = 0.0,
            billingActive = false,
            tagline = "Essential training, SA meals & health tracking for every body.",
            features = listOf(
                "Beginner, Home & Gym starter workouts",
                "South African affordable meal library",
                "Water, steps, sleep & measurement tracker",
                "Personal goals & grocery shopping lists",
                "Custom workout & hydration reminder toggles"
            ),
            active = true
        ),
        MembershipPlan(
            id = "plan_premium",
            name = "FITLIFE 360 Pro",
            tier = "PREMIUM",
            monthlyPriceZar = 149.0,
            annualPriceZar = 1490.0,
            billingActive = false,
            tagline = "Structured progressive programmes & expanded meal plans (ZAR billing ready).",
            features = listOf(
                "All Free features included",
                "Advanced gym hypertrophy & conditioning tracks",
                "Expanded weekly batch-prep SA meal plans",
                "Priority member challenges & weekly insights",
                "Live payment gateway integration coming soon"
            ),
            active = true
        )
    )

    val announcements: List<Announcement> = listOf(
        Announcement(
            id = "ann_consistency",
            title = "Progress Over Perfection",
            message = "A 20-minute home walk or stretch still counts. Sustainable fitness is built one steady week at a time — never by crash diets.",
            category = "MOTIVATION",
            active = true
        ),
        Announcement(
            id = "ann_hydration",
            title = "Hydration Check",
            message = "Sip a glass of water before each meal and after training. Consistent hydration supports energy, recovery, and focus.",
            category = "RECOVERY",
            active = true
        ),
        Announcement(
            id = "ann_budget_sa",
            title = "Smart SA Nutrition",
            message = "Sugar beans, lentils, eggs, morogo, and pilchards pack serious protein per Rand. Browse the Nutrition Centre to build your budget grocery list.",
            category = "NUTRITION",
            active = true
        )
    )
}
