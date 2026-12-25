package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MerchantRaiders = card("Merchant Raiders") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature or another Pirate you control enters, tap up to one target creature. That " +
        "creature doesn't untap during its controller's untap step for as long as you control this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Pirate").youControl()).enters()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            t,
            Duration.WhileYouControlSource("Merchant Raiders"),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Deruchenko Alexander"
        flavorText = "\"Tell you what, you keep the rope.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fad152da-057d-4805-9e0c-3842ad43e336.jpg?1783928856"
        ruling("2020-11-10", "The ability stopping the creature from untapping will continue to apply to it even if the creature changes controllers.")
        ruling("2020-11-10", "The triggered ability can target any creature, including one that is already tapped. In that case, the creature stays tapped and won't untap during its controller's untap step.")
        ruling("2020-11-10", "If another player gains control of Merchant Raiders, the creature will no longer be affected by the ability stopping it from untapping, even if you later regain control of Merchant Raiders.")
    }
}
