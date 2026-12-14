package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Dormant Sliver
 * {2}{G}{U}
 * Creature — Sliver
 * 2/2
 * All Sliver creatures have defender.
 * All Slivers have "When this permanent enters, draw a card."
 *
 * Defender reaches Sliver *creatures*; the enters trigger reaches every Sliver *permanent*. The
 * entering Sliver is the granted trigger's source, so its own controller draws.
 */
val DormantSliver = card("Dormant Sliver") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Sliver creatures have defender.\n" +
        "All Slivers have \"When this permanent enters, draw a card.\""

    staticAbility {
        ability = GrantKeyword(
            Keyword.DEFENDER,
            GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                effect = Effects.DrawCards(1)
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Lars Grant-West"
        flavorText = "\"It triggers the hive's period of Ætheric fertility—a time when even feeding is a lower priority than reproduction.\"\n—Rukarumel, field journal"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b549e959-aa43-4ccc-8c45-ea357c25fb8c.jpg?1783943134"
        ruling("2021-03-19", "The last ability Dormant Sliver grants itself triggers when it enters the battlefield.")
        ruling("2021-03-19", "The controller of the Sliver that enters the battlefield draws a card, not necessarily the controller of Dormant Sliver.")
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
    }
}
