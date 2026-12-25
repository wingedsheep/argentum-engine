package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TreacherousVampire = card("Treacherous Vampire") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature attacks or blocks, sacrifice it unless you exile a card from your graveyard.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +2/+2 and has \"When this creature dies, you lose 6 life.\""

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Exile(zone = Zone.GRAVEYARD),
            suffer = Effects.SacrificeTarget(EffectTarget.Self),
        )
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dies()
                effect = Effects.LoseLife(6, EffectTarget.Controller)
            },
            filter = GroupFilter.source(),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a00562ae-b8b4-4f8f-8ea8-15d20568997d.jpg"
    }
}
