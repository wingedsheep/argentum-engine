package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DreamsOfTheDead = card("Dreams of the Dead") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{1}{U}: Return target white or black creature card from your graveyard to the battlefield. That " +
        "creature gains \"Cumulative upkeep {2}.\" If the creature would leave the battlefield, exile it " +
        "instead of putting it anywhere else. (At the beginning of its controller's upkeep, that player " +
        "puts an age counter on it, then sacrifices it unless they pay its upkeep cost for each age " +
        "counter on it.)"

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        target(TargetFilter.CreatureInYourGraveyard.withAnyColor(Color.WHITE, Color.BLACK))
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(returned) {
                run(Effects.GrantKeyword(Keyword.CUMULATIVE_UPKEEP, returned.asTarget, Duration.Permanent))
                run(Effects.GrantTriggeredAbility(
                    cumulativeUpkeepAbility(ManaCost.parse("{2}")), returned.asTarget, Duration.Permanent
                ))
                run(Effects.GrantExileOnLeave(returned.asTarget))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93372854-57e7-4db7-a1a6-376c9f49a514.jpg?1783947516"
        ruling("2013-04-15", "If a permanent has multiple instances of cumulative upkeep, each triggers separately. However, the age counters are not connected to any particular ability; each cumulative upkeep ability will count the total number of age counters on the permanent at the time that ability resolves.")
        ruling("2008-10-01", "If a creature returned to the battlefield with Dreams of the Dead would leave the battlefield for any reason, it’s exiled instead — unless the spell or ability that’s causing the creature to leave the battlefield is actually trying to exile it! In that case, it succeeds at exiling it. If it later returns the creature card to the battlefield (as Oblivion Ring or Flickerwisp might, for example), the creature card will return to the battlefield as a new object with no relation to its previous existence.")
        ruling("2004-10-04", "This is a replacement effect.")
    }
}
