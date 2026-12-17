package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dralnu, Lich Lord
 * {3}{U}{B}
 * Legendary Creature — Zombie Wizard
 * 3/3
 * If damage would be dealt to Dralnu, sacrifice that many permanents instead.
 * {T}: Target instant or sorcery card in your graveyard gains flashback until end of turn. The
 * flashback cost is equal to its mana cost.
 *
 * The first ability is an "instead" replacement ([ReplaceDamageWith]), not prevention: Dralnu is
 * never dealt the damage (no lifelink, no deathtouch), damage that can't be prevented is replaced too,
 * and Dralnu may be one of the permanents sacrificed. With fewer permanents than the damage, all of
 * them are sacrificed (rulings).
 */
val DralnuLichLord = card("Dralnu, Lich Lord") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Zombie Wizard"
    power = 3
    toughness = 3
    oracleText = "If damage would be dealt to Dralnu, sacrifice that many permanents instead.\n" +
        "{T}: Target instant or sorcery card in your graveyard gains flashback until end of turn. " +
        "The flashback cost is equal to its mana cost. (You may cast that card from your graveyard " +
        "for its flashback cost. Then exile it.)"

    replacementEffect(
        ReplaceDamageWith(
            Effects.Sacrifice(GameObjectFilter.Permanent, DynamicAmounts.wouldBeDamage(), EffectTarget.Controller)
        )
    )

    activatedAbility {
        cost = Costs.Tap
        val target = target(TargetFilter.InstantOrSorceryInGraveyard.ownedByYou())
        effect = Effects.GrantFlashback(target)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "237"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3828efe-cbe1-473c-8dde-60ea9aaf23a2.jpg?1783943203"
    }
}
