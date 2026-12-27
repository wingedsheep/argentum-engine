package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OpalEyeKondasYojimbo = card("Opal-Eye, Konda's Yojimbo") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Fox Samurai"
    power = 1
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "{T}: The next time a source of your choice would deal damage this turn, that damage is dealt to Opal-Eye instead.\n" +
        "{1}{W}: Prevent the next 1 damage that would be dealt to Opal-Eye this turn."

    keywords(Keyword.DEFENDER)

    keywordAbility(KeywordAbility.bushido(1))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = null,
            redirectTo = EffectTarget.Self,
            scope = RedirectScope.NEXT_BATCH
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.PreventNextDamage(1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e08d5618-4fe0-4ae5-af16-696467aae02d.jpg?1783944212"
    }
}
