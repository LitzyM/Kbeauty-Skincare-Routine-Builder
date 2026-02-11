const form = document.getElementById("routineForm");
const amOutput = document.getElementById("amOutput");
const pmOutput = document.getElementById("pmOutput");
const weeklyOutput = document.getElementById("weeklyOutput");

form.addEventListener("submit", (e) => {
  e.preventDefault();

  const age = Number(document.getElementById("age").value);
  const skinType = document.getElementById("skinType").value;
  const routineLevel = document.getElementById("routineLevel").value;

  const concerns = Array.from(form.querySelectorAll('input[type="checkbox"]:checked'))
    .map(cb => cb.value);

  const amRoutine = buildRoutine(skinType, concerns, true, false, routineLevel);
  const pmRoutine = buildRoutine(skinType, concerns, false, true, routineLevel);
  const weeklyPlan = buildWeeklyPlan(skinType, concerns);

  renderList(amOutput, amRoutine, "ol");
  renderList(pmOutput, pmRoutine, "ol");
  renderList(weeklyOutput, weeklyPlan.length ? weeklyPlan : ["No weekly actives plan needed."], "ul");
});

function renderList(el, items, type) {
  el.innerHTML = "";
  items.forEach(item => {
    const li = document.createElement("li");
    li.textContent = item;
    el.appendChild(li);
  });
}

function stepsTarget(level) {
  if (level.startsWith("Minimal")) return 4;
  if (level.startsWith("Standard")) return 5;
  return 7;
}

function buildRoutine(skinType, concerns, isAM, isPM, level) {
  const target = stepsTarget(level);
  const steps = [];

  steps.push(`Cleanser → ${cleanserRec(skinType)}`);

  if (target >= 5) steps.push(`Toner/Essence → ${tonerEssenceRec(skinType, concerns)}`);
  else steps.push(`Optional Toner → Hydrating toner (Hyaluronic Acid / Glycerin)`);

  steps.push(`Serum/Treatment → ${treatmentBlock(skinType, concerns, isAM, isPM)}`);

  if (target === 7) {
    steps.push(`Ampoule/Booster (optional) → ${boosterRec(skinType, concerns)}`);
    steps.push(`Moisturizer → ${moisturizerRec(skinType, concerns)}`);
    steps.push(`Optional Mask → ${maskRec(skinType, concerns, isPM)}`);
    steps.push(isAM ? `Sunscreen → SPF 30+ (daily, no skipping)` : `Optional Sleeping Pack → ${sleepingPackRec(skinType, concerns)}`);
    addSafetyNotes(steps, skinType, concerns, isAM, isPM);
    return steps;
  }

  steps.push(`Moisturizer → ${moisturizerRec(skinType, concerns)}`);

  if (target >= 5) {
    steps.push(isAM
      ? `Sunscreen → SPF 30+ (daily)`
      : `Optional Last Step → ${sleepingPackRec(skinType, concerns)}`
    );
  } else {
    steps.push(isAM
      ? `Sunscreen (Required) → SPF 30+ (always)`
      : `Optional Last Step → Skip if fine, or use a light sleeping pack if dry.`
    );
  }

  addSafetyNotes(steps, skinType, concerns, isAM, isPM);
  return steps;
}

function cleanserRec(skinType) {
  if (skinType === "Oily") return "Low-pH gentle gel cleanser (not stripping)";
  if (skinType === "Dry") return "Creamy/hydrating cleanser (barrier-friendly)";
  if (skinType === "Combination") return "Gentle gel cleanser; focus T-zone (don’t over-strip cheeks)";
  if (skinType === "Sensitive") return "Fragrance-free gentle cleanser (minimal ingredients)";
  return "Gentle cleanser";
}

function tonerEssenceRec(skinType, concerns) {
  const picks = ["Hyaluronic Acid / Glycerin (hydration)"];
  if (concerns.includes("Dehydrated") || skinType === "Dry") picks.push("Panthenol (B5) (comfort)");
  if (skinType === "Sensitive" || concerns.includes("Redness")) picks.push("Centella (Cica) / Madecassoside (soothing)");
  if (skinType === "Oily" || concerns.includes("Oil Control")) picks.push("Green tea / EGCG (calming, helps oil look)");
  return picks.join(" + ");
}

function boosterRec(skinType, concerns) {
  if (skinType === "Sensitive" || concerns.includes("Redness")) return "Cica booster (Centella / Madecassoside)";
  if (concerns.includes("Dehydrated") || skinType === "Dry") return "Barrier booster (Ceramides / Panthenol)";
  if (skinType === "Oily" || concerns.includes("Oil Control")) return "Niacinamide booster (oil balance + pore look)";
  return "Hydrating booster (HA + glycerin)";
}

function moisturizerRec(skinType, concerns) {
  const picks = [];
  if (skinType === "Oily") picks.push("Light gel-cream (non-greasy)");
  else if (skinType === "Dry") picks.push("Thicker cream (seal hydration)");
  else if (skinType === "Combination") picks.push("Light cream; apply more on dry areas");
  else if (skinType === "Sensitive") picks.push("Fragrance-free calming moisturizer");
  else picks.push("Moisturizer that feels comfortable");

  if (skinType === "Dry" || skinType === "Sensitive" || concerns.includes("Dehydrated") || concerns.includes("Redness")) {
    picks.push("Ceramides (barrier support)");
  }
  return picks.join(" + ");
}

function maskRec(skinType, concerns, isPM) {
  if (!isPM) return "Sheet mask is better at night; skip in AM.";
  if (skinType === "Sensitive" || concerns.includes("Redness")) return "Soothing mask: Centella / Panthenol / Ceramides";
  if (concerns.includes("Dehydrated") || skinType === "Dry") return "Hydrating mask: HA + glycerin (skip strong actives same night)";
  return "Hydrating sheet mask (simple ingredients)";
}

function sleepingPackRec(skinType, concerns) {
  if (skinType === "Oily") return "Light sleeping pack (optional) — skip if it feels heavy";
  if (skinType === "Dry" || concerns.includes("Dehydrated")) return "Sleeping pack/occlusive layer to lock in moisture";
  if (skinType === "Sensitive" || concerns.includes("Redness")) return "Barrier sleeping pack (ceramides + panthenol; fragrance-free)";
  return "Optional sleeping pack if you want extra moisture";
}

function treatmentBlock(skinType, concerns, isAM, isPM) {
  const treatments = [];
  const wantsBHA = concerns.includes("Acne");
  const wantsRetinoid = concerns.includes("Aging") && isPM;

  if (skinType === "Oily" || skinType === "Combination" || concerns.includes("Oil Control")) {
    treatments.push("Niacinamide (oil balance + barrier support)");
  }

  if (skinType === "Sensitive" || concerns.includes("Redness")) {
    treatments.push("Centella (Cica) / Madecassoside (soothing)");
  }

  if (concerns.includes("Dehydrated") || skinType === "Dry") {
    treatments.push("Hyaluronic Acid serum (hydration layer)");
  }

  if (concerns.includes("Hyperpigmentation")) {
    if (isAM) treatments.push("Vitamin C (AM brightening) + SPF");
    if (isPM) treatments.push("Azelaic Acid (PM option for tone)");
  }

  if (isPM) {
    if (wantsBHA && wantsRetinoid) treatments.push("Tonight choose ONE: Retinoid OR BHA (don’t stack at first)");
    else if (wantsRetinoid) treatments.push("Retinoid (PM only) — start 2–3 nights/week");
    else if (wantsBHA) treatments.push("BHA (Salicylic Acid) — start 2–3x/week");
  } else {
    if (wantsBHA) treatments.push("AM tip: keep it gentle; do BHA mostly at night");
    if (concerns.includes("Aging")) treatments.push("Peptides (AM-friendly) + SPF focus");
  }

  return treatments.length
    ? treatments.join(" | ")
    : "Barrier-first: hydrating serum (HA/glycerin) or skip treatment for now";
}

function addSafetyNotes(steps, skinType, concerns, isAM, isPM) {
  if (skinType === "Sensitive" && (concerns.includes("Acne") || concerns.includes("Aging"))) {
    steps.push("⚠️ Sensitive tip → Introduce actives slowly (1–2x/week). Don’t stack multiple actives early on.");
  }
  if (isPM && concerns.includes("Acne")) {
    steps.push("⚠️ Acne tip → If you use BHA, avoid over-cleansing. Barrier damage can worsen breakouts.");
  }
  if (isAM && concerns.includes("Hyperpigmentation")) {
    steps.push("⚠️ Hyperpigmentation tip → SPF daily is what makes brightening work.");
  }
  if (isPM && concerns.includes("Aging")) {
    steps.push("⚠️ Retinoid tip → Use moisturizer after. Start low/slow.");
  }
}

function buildWeeklyPlan(skinType, concerns) {
  const plan = [];
  const acne = concerns.includes("Acne");
  const aging = concerns.includes("Aging");
  const sensitive = skinType === "Sensitive";

  if (!acne && !aging) return plan;

  if (acne && aging) {
    if (sensitive) {
      plan.push("Sensitive schedule: 1 Retinoid night + 1 BHA night per week at first.");
      plan.push("Example: Tue = Retinoid, Fri = BHA. Other nights = hydrate + barrier.");
    } else {
      plan.push("Balanced schedule: 3 Retinoid nights + 2 BHA nights per week (alternate).");
      plan.push("Example: Mon Retinoid, Tue Barrier, Wed BHA, Thu Barrier, Fri Retinoid, Sat Barrier, Sun BHA");
    }
    plan.push("Barrier nights = hydrating toner/essence + ceramide moisturizer (no strong actives).");
    return plan;
  }

  if (aging) {
    plan.push(sensitive
      ? "Start Retinoid 1 night/week, then 2 nights/week if no irritation."
      : "Start Retinoid 2–3 nights/week (PM). Increase slowly if your skin is happy.");
  }
  if (acne) {
    plan.push(sensitive
      ? "Start BHA 1 night/week, then 2 nights/week if no irritation."
      : "Start BHA 2–3 nights/week (PM). Don’t use on the same nights as retinoid at first.");
  }
  return plan;
}
