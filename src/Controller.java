import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Controller {

    // ---------- App State ----------
    private int age;
    private String selectedSkinType;
    private ArrayList<String> selectedConcerns = new ArrayList<>();
    private String routineLevel;  // "Minimal", "Standard", "Full"

    // ---------- Options ----------
    private final ArrayList<String> skinTypes =
            new ArrayList<>(List.of("Oily", "Dry", "Combination", "Sensitive"));

    private final ArrayList<String> concernsList =
            new ArrayList<>(List.of("Acne", "Dehydrated", "Aging", "Redness", "Hyperpigmentation", "Oil Control"));

    private final ArrayList<String> routineLevels =
            new ArrayList<>(List.of("Minimal (3-4 steps)", "Standard (5 steps)", "Full K-Beauty (7 steps)"));

    private final Scanner scnr = new Scanner(System.in);

    // ---------- Main ----------
    public static void main(String[] args) {
        new Controller().run();
    }

    // ---------- Run ----------
    public void run() {
        System.out.println("~~~ K-Beauty Skincare Routine Builder (Ingredient-focused) ~~~");

        age = promptPositiveInt("Enter your age: ");
        selectedSkinType = promptSingleChoice("Select your skin type:", skinTypes);
        selectedConcerns = promptMultiChoice("Select your skin concerns (Enter 0 when done):", concernsList);
        routineLevel = promptSingleChoice("How many steps do you want?", routineLevels);

        System.out.println("\n~~~ Your Input ~~~");
        System.out.println("Age: " + age);
        System.out.println("Skin Type: " + selectedSkinType);
        System.out.println("Concerns: " + (selectedConcerns.isEmpty() ? "[None]" : selectedConcerns));
        System.out.println("Routine: " + routineLevel);

        // Build BOTH routines
        ArrayList<String> amRoutine = buildRoutine(selectedSkinType, selectedConcerns, true, false, routineLevel);
        ArrayList<String> pmRoutine = buildRoutine(selectedSkinType, selectedConcerns, false, true, routineLevel);

        printRoutine(amRoutine, "AM");
        printRoutine(pmRoutine, "PM");

        // Weekly plan (only if relevant)
        ArrayList<String> weeklyPlan = buildWeeklyPlan(selectedSkinType, selectedConcerns);
        if (!weeklyPlan.isEmpty()) {
            System.out.println("\n~~~ Weekly Plan (Actives) ~~~");
            for (String line : weeklyPlan) {
                System.out.println("- " + line);
            }
        }

        System.out.println("\nNotes:");
        System.out.println("- Patch test new products.");
        System.out.println("- Add ONE new active at a time (give it 1–2 weeks).");
        System.out.println("- If irritation happens: simplify to cleanser + moisturizer + SPF (AM).");
    }

    // ============================================================
    //                     ROUTINE BUILDER
    // ============================================================

    private ArrayList<String> buildRoutine(String skinType, ArrayList<String> concerns, boolean isAM, boolean isPM, String level) {
        int stepsTarget = level.startsWith("Minimal") ? 4 : level.startsWith("Standard") ? 5 : 7;

        ArrayList<String> steps = new ArrayList<>();

        // Step 1: Cleanser
        steps.add(stepLine(1, "Cleanser", cleanserRec(skinType)));

        // Step 2: Toner / Essence (hydration layer)
        if (stepsTarget >= 5) {
            steps.add(stepLine(2, "Toner/Essence", tonerEssenceRec(skinType, concerns)));
        } else {
            steps.add(stepLine(2, "Optional Toner", "Hydrating toner (Hyaluronic Acid / Glycerin)"));
        }

        // Step 3: Serum / Treatment
        steps.add(stepLine(3, "Serum/Treatment", buildTreatmentBlock(skinType, concerns, isAM, isPM)));

        // Full routine extras (K-beauty vibe)
        if (stepsTarget == 7) {
            steps.add(stepLine(4, "Ampoule/Booster (optional)", boosterRec(skinType, concerns)));
            steps.add(stepLine(5, "Moisturizer", moisturizerRec(skinType, concerns)));
            steps.add(stepLine(6, "Optional Mask", maskRec(skinType, concerns, isPM)));

            if (isAM) {
                steps.add(stepLine(7, "Sunscreen", "SPF 30+ (daily, no skipping)"));
            } else {
                steps.add(stepLine(7, "Optional Sleeping Pack", sleepingPackRec(skinType, concerns)));
            }

            addSafetyNotes(steps, skinType, concerns, isAM, isPM);
            return steps;
        }

        // Standard / Minimal: Moisturizer is step 4
        steps.add(stepLine(4, "Moisturizer", moisturizerRec(skinType, concerns)));

        // Step 5: Sunscreen (AM) / optional occlusive (PM)
        if (stepsTarget >= 5) {
            if (isAM) steps.add(stepLine(5, "Sunscreen", "SPF 30+ (daily, especially for acne marks + hyperpigmentation + aging)"));
            else steps.add(stepLine(5, "Optional Last Step", sleepingPackRec(skinType, concerns)));
        } else {
            // Minimal: still force SPF in AM
            if (isAM) steps.add(stepLine(5, "Sunscreen (Required)", "SPF 30+ (always)"));
            else steps.add(stepLine(5, "Optional Last Step", "Skip if fine, or use a light sleeping pack if dry."));
        }

        addSafetyNotes(steps, skinType, concerns, isAM, isPM);
        return steps;
    }

    // ============================================================
    //                      RECOMMENDATIONS
    // ============================================================

    private String cleanserRec(String skinType) {
        if (skinType.equalsIgnoreCase("Oily")) return "Low-pH gentle gel cleanser (not stripping)";
        if (skinType.equalsIgnoreCase("Dry")) return "Creamy/hydrating cleanser (barrier-friendly)";
        if (skinType.equalsIgnoreCase("Combination")) return "Gentle gel cleanser; focus T-zone (don’t over-strip cheeks)";
        if (skinType.equalsIgnoreCase("Sensitive")) return "Fragrance-free gentle cleanser (minimal ingredients)";
        return "Gentle cleanser";
    }

    private String tonerEssenceRec(String skinType, ArrayList<String> concerns) {
        ArrayList<String> picks = new ArrayList<>();
        picks.add("Hyaluronic Acid / Glycerin (hydration)");

        if (concerns.contains("Dehydrated") || skinType.equalsIgnoreCase("Dry")) picks.add("Panthenol (B5) (comfort)");
        if (skinType.equalsIgnoreCase("Sensitive") || concerns.contains("Redness")) picks.add("Centella (Cica) / Madecassoside (soothing)");
        if (skinType.equalsIgnoreCase("Oily") || concerns.contains("Oil Control")) picks.add("Green tea / EGCG (calming, helps oil look)");

        return String.join(" + ", picks);
    }

    private String boosterRec(String skinType, ArrayList<String> concerns) {
        if (skinType.equalsIgnoreCase("Sensitive") || concerns.contains("Redness")) return "Cica booster (Centella / Madecassoside)";
        if (concerns.contains("Dehydrated") || skinType.equalsIgnoreCase("Dry")) return "Barrier booster (Ceramides / Panthenol)";
        if (skinType.equalsIgnoreCase("Oily") || concerns.contains("Oil Control")) return "Niacinamide booster (oil balance + pore look)";
        return "Hydrating booster (HA + glycerin)";
    }

    private String moisturizerRec(String skinType, ArrayList<String> concerns) {
        ArrayList<String> picks = new ArrayList<>();

        if (skinType.equalsIgnoreCase("Oily")) picks.add("Light gel-cream (non-greasy)");
        else if (skinType.equalsIgnoreCase("Dry")) picks.add("Thicker cream (seal hydration)");
        else if (skinType.equalsIgnoreCase("Combination")) picks.add("Light cream; apply more on dry areas");
        else if (skinType.equalsIgnoreCase("Sensitive")) picks.add("Fragrance-free calming moisturizer");
        else picks.add("Moisturizer that feels comfortable");

        if (skinType.equalsIgnoreCase("Dry") || skinType.equalsIgnoreCase("Sensitive")
                || concerns.contains("Dehydrated") || concerns.contains("Redness")) {
            picks.add("Ceramides (barrier support)");
        }

        return String.join(" + ", picks);
    }

    private String maskRec(String skinType, ArrayList<String> concerns, boolean isPM) {
        if (!isPM) return "Sheet mask is better at night; skip in AM.";
        if (skinType.equalsIgnoreCase("Sensitive") || concerns.contains("Redness")) return "Soothing mask: Centella / Panthenol / Ceramides";
        if (concerns.contains("Dehydrated") || skinType.equalsIgnoreCase("Dry")) return "Hydrating mask: HA + glycerin (skip strong actives same night)";
        return "Hydrating sheet mask (simple ingredients)";
    }

    private String sleepingPackRec(String skinType, ArrayList<String> concerns) {
        if (skinType.equalsIgnoreCase("Oily")) return "Light sleeping pack (optional) — skip if it feels heavy";
        if (skinType.equalsIgnoreCase("Dry") || concerns.contains("Dehydrated")) return "Sleeping pack/occlusive layer to lock in moisture";
        if (skinType.equalsIgnoreCase("Sensitive") || concerns.contains("Redness")) return "Barrier sleeping pack (ceramides + panthenol; fragrance-free)";
        return "Optional sleeping pack if you want extra moisture";
    }

    /**
     * Treatment logic:
     * - uses skin type + concerns
     * - respects AM/PM
     * - avoids recommending Retinoid + BHA together in the same PM routine
     */
    private String buildTreatmentBlock(String skinType, ArrayList<String> concerns, boolean isAM, boolean isPM) {
        ArrayList<String> treatments = new ArrayList<>();

        boolean wantsBHA = concerns.contains("Acne");
        boolean wantsRetinoid = concerns.contains("Aging") && isPM;

        // Base flexible (common K-beauty)
        if (skinType.equalsIgnoreCase("Oily") || skinType.equalsIgnoreCase("Combination") || concerns.contains("Oil Control")) {
            treatments.add("Niacinamide (oil balance + barrier support)");
        }

        // Calming
        if (skinType.equalsIgnoreCase("Sensitive") || concerns.contains("Redness")) {
            treatments.add("Centella (Cica) / Madecassoside (soothing)");
        }

        // Hydration
        if (concerns.contains("Dehydrated") || skinType.equalsIgnoreCase("Dry")) {
            treatments.add("Hyaluronic Acid serum (hydration layer)");
        }

        // Hyperpigmentation
        if (concerns.contains("Hyperpigmentation")) {
            if (isAM) treatments.add("Vitamin C (AM brightening) + SPF");
            if (isPM) treatments.add("Azelaic Acid (PM option for tone)");
        }

        // Acne / Aging actives (AM/PM rules)
        if (isPM) {
            if (wantsBHA && wantsRetinoid) {
                treatments.add("Tonight choose ONE: Retinoid OR BHA (don’t stack at first)");
            } else if (wantsRetinoid) {
                treatments.add("Retinoid (PM only) — start 2–3 nights/week");
            } else if (wantsBHA) {
                treatments.add("BHA (Salicylic Acid) — start 2–3x/week");
            }
        } else { // AM
            if (wantsBHA) treatments.add("AM tip: keep it gentle; do BHA mostly at night");
            if (concerns.contains("Aging")) treatments.add("Peptides (AM-friendly) + SPF focus");
        }

        if (treatments.isEmpty()) return "Barrier-first: hydrating serum (HA/glycerin) or skip treatment for now";
        return String.join(" | ", treatments);
    }

    private void addSafetyNotes(ArrayList<String> steps, String skinType, ArrayList<String> concerns, boolean isAM, boolean isPM) {
        if (skinType.equalsIgnoreCase("Sensitive") && (concerns.contains("Acne") || concerns.contains("Aging"))) {
            steps.add("⚠️ Sensitive tip → Introduce actives slowly (1–2x/week). Don’t stack multiple actives early on.");
        }
        if (isPM && concerns.contains("Acne")) {
            steps.add("⚠️ Acne tip → If you use BHA, avoid over-cleansing. Barrier damage can worsen breakouts.");
        }
        if (isAM && concerns.contains("Hyperpigmentation")) {
            steps.add("⚠️ Hyperpigmentation tip → SPF daily is what makes brightening work.");
        }
        if (isPM && concerns.contains("Aging")) {
            steps.add("⚠️ Retinoid tip → Use moisturizer after. Start low/slow.");
        }
    }

    // ============================================================
    //                      WEEKLY PLAN
    // ============================================================

    private ArrayList<String> buildWeeklyPlan(String skinType, ArrayList<String> concerns) {
        ArrayList<String> plan = new ArrayList<>();

        boolean acne = concerns.contains("Acne");
        boolean aging = concerns.contains("Aging");
        boolean sensitive = skinType.equalsIgnoreCase("Sensitive");

        if (!acne && !aging) return plan;

        // Core rule: don’t stack retinoid + BHA early on; alternate
        if (acne && aging) {
            if (sensitive) {
                plan.add("Sensitive schedule: 1 Retinoid night + 1 BHA night per week at first.");
                plan.add("Example: Tue = Retinoid, Fri = BHA. Other nights = hydrate + barrier.");
            } else {
                plan.add("Balanced schedule: 3 Retinoid nights + 2 BHA nights per week (alternate).");
                plan.add("Example: Mon Retinoid, Tue Barrier, Wed BHA, Thu Barrier, Fri Retinoid, Sat Barrier, Sun BHA");
            }
            plan.add("Barrier nights = hydrating toner/essence + ceramide moisturizer (no strong actives).");
            return plan;
        }

        if (aging) {
            plan.add(sensitive
                    ? "Start Retinoid 1 night/week, then 2 nights/week if no irritation."
                    : "Start Retinoid 2–3 nights/week (PM). Increase slowly if your skin is happy.");
        }

        if (acne) {
            plan.add(sensitive
                    ? "Start BHA 1 night/week, then 2 nights/week if no irritation."
                    : "Start BHA 2–3 nights/week (PM). Don’t use on the same nights as retinoid at first.");
        }

        return plan;
    }

    // ============================================================
    //                        PRINTING
    // ============================================================

    private void printRoutine(ArrayList<String> routine, String label) {
        System.out.println("\n~~~ " + label + " Routine ~~~");
        for (String line : routine) {
            System.out.println(line);
        }
    }

    private String stepLine(int number, String stepName, String rec) {
        return number + ") " + stepName + " → " + rec;
    }

    // ============================================================
    //                        INPUT HELPERS
    // ============================================================

    private int promptPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scnr.hasNextInt()) {
                int n = scnr.nextInt();
                scnr.nextLine();
                if (n > 0) return n;
                System.out.println("Please enter a positive number.");
            } else {
                scnr.nextLine();
                System.out.println("Please enter a number.");
            }
        }
    }

    private String promptSingleChoice(String title, ArrayList<String> options) {
        while (true) {
            System.out.println("\n" + title);
            for (int i = 0; i < options.size(); i++) {
                System.out.println((i + 1) + ". " + options.get(i));
            }
            System.out.print("Choice: ");

            if (scnr.hasNextInt()) {
                int choice = scnr.nextInt();
                scnr.nextLine();
                if (choice >= 1 && choice <= options.size()) return options.get(choice - 1);
            } else {
                scnr.nextLine();
            }
            System.out.println("Invalid choice. Try again.");
        }
    }

    private ArrayList<String> promptMultiChoice(String title, ArrayList<String> options) {
        ArrayList<String> selected = new ArrayList<>();
        System.out.println("\n" + title);

        while (true) {
            for (int i = 0; i < options.size(); i++) {
                System.out.println((i + 1) + ". " + options.get(i));
            }
            System.out.println("0. Done");
            System.out.print("Choice: ");

            if (scnr.hasNextInt()) {
                int choice = scnr.nextInt();
                scnr.nextLine();

                if (choice == 0) return selected;

                if (choice >= 1 && choice <= options.size()) {
                    String item = options.get(choice - 1);
                    if (!selected.contains(item)) selected.add(item);
                    else System.out.println("Already selected.");
                } else {
                    System.out.println("Invalid option.");
                }
            } else {
                scnr.nextLine();
                System.out.println("Please enter a number.");
            }
        }
    }
}
