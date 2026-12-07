package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vectis Dominator — Alara Reborn #84 (canonical printing)
 * {1}{W}{B} · Artifact Creature — Human Wizard · 0/2
 *
 * {T}: Tap target creature unless its controller pays 2 life.
 *
 * Thrull Wizard's punisher shape pointed at a creature: [Effects.PayOrSuffer] whose payer is
 * [EffectTarget.TargetController] — the targeted creature's controller, not Vectis Dominator's —
 * deciding at resolution whether to pay 2 life (CR 119.4: only while their life total is at
 * least 2) or have the creature tapped.
 */
val VectisDominator = card("Vectis Dominator") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Artifact Creature — Human Wizard"
    power = 0
    toughness = 2
    oracleText = "{T}: Tap target creature unless its controller pays 2 life."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.PayLife(2),
            suffer = Effects.Tap(creature),
            player = EffectTarget.TargetController,
            consequenceDescription = "tap that creature",
        )
        description = "{T}: Tap target creature unless its controller pays 2 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"I appreciate the artistry of the telemins, but the creatures of the other worlds provide a much more dramatic performance.\"\n—Ennor, mentalist"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cfb7589-a53e-4580-bd92-641fd4785934.jpg?1783942424"
    }
}
