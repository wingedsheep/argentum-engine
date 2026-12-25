package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VanguardOfTheRestless = card("Vanguard of the Restless") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit Knight"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Spirits you control get +1/+1 for each time you've cast your commander from the command zone this " +
        "game.\n" +
        "Whenever a Spirit you control enters, you may pay {2}{W}. If you do, return this card from your " +
        "graveyard to the battlefield."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Spirit")),
            powerBonus = DynamicAmounts.commanderCastCount(),
            toughnessBonus = DynamicAmounts.commanderCastCount()
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Spirit")).enters()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(ManaCost.parse("{2}{W}"), Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91211c56-b562-4889-8c5c-110c42be62c8.jpg?1783903864"
        ruling("2026-03-20", "If you have more than one commander (probably because of a partner ability), Vanguard of the Restless's second ability counts the total number of times you've cast each of your commanders from the command zone.")
        ruling("2026-03-20", "Vanguard of the Restless's second ability counts each time you've cast your commander from the command zone, even the times it was countered or when your commander spell is still on the stack.")
    }
}
