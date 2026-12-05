package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hand of Emrakul
 * {9}
 * Creature — Eldrazi
 * 7/7
 *
 * You may sacrifice four Eldrazi Spawn rather than pay this spell's mana cost.
 * Annihilator 1
 *
 * Modeling notes:
 *  - The alternative cost is Demon of Death's Gate's shape: a `{0}` [SelfAlternativeCost]
 *    whose only real payment is sacrificing four permanents. "Eldrazi Spawn" is any
 *    permanent with both the Eldrazi and Spawn subtypes (Brood Birthing's filter), so a
 *    non-token Eldrazi Spawn counts too.
 *  - Annihilator is a display-only [KeywordAbility.Numeric]; its behaviour is lowered to the
 *    attack trigger it abbreviates, as on Artisan of Kozilek.
 */
val HandOfEmrakul = card("Hand of Emrakul") {
    manaCost = "{9}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 7
    toughness = 7
    oracleText = "You may sacrifice four Eldrazi Spawn rather than pay this spell's mana cost.\n" +
        "Annihilator 1 (Whenever this creature attacks, defending player sacrifices a permanent " +
        "of their choice.)"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(
                GameObjectFilter.Permanent.withSubtype("Eldrazi").withSubtype("Spawn"),
                count = 4
            )
        )
    )

    keywordAbility(KeywordAbility.annihilator(1))

    // Annihilator 1 — the lowering of the display-only keyword ability above.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            1,
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
        description = "Annihilator 1"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Chippy"
        flavorText = "\"I believed in a beautiful god. But this is the true face of the divine.\"\n—Ayli, Kamsa cleric"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84d602f4-5876-416a-95e5-821a285358bf.jpg?1783942012"
    }
}
