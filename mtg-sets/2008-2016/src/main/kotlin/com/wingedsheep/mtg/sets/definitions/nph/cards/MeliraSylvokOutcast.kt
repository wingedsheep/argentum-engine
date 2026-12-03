package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.PlayersCantGetCounters
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Melira, Sylvok Outcast
 * {1}{G}
 * Legendary Creature — Human Scout
 * 2/2
 * You can't get poison counters.
 * Creatures you control can't have -1/-1 counters put on them.
 * Creatures your opponents control lose infect.
 *
 * Three statics. [PlayersCantGetCounters] scoped to you and poison is read by every player
 * counter placement (effects, infect/toxic damage, proliferate, ward costs). The kind-scoped
 * [CantReceiveCounters] is checked at the engine's counter-placement chokepoint, so it covers
 * effects, wither/infect damage, enters-with counters (persist) and proliferate. The infect loss
 * is a plain layer-6 [RemoveKeywordStatic] — timestamp-ordered, so a later grant wins (ruling).
 */
val MeliraSylvokOutcast = card("Melira, Sylvok Outcast") {
    manaCost = "{1}{G}"
    typeLine = "Legendary Creature — Human Scout"
    power = 2
    toughness = 2
    oracleText = "You can't get poison counters.\n" +
        "Creatures you control can't have -1/-1 counters put on them.\n" +
        "Creatures your opponents control lose infect."

    staticAbility {
        ability = PlayersCantGetCounters(Player.You, CounterType.POISON)
    }
    staticAbility {
        ability = CantReceiveCounters(GroupFilter.AllCreaturesYouControl, CounterType.MINUS_ONE_MINUS_ONE)
    }
    staticAbility {
        ability = RemoveKeywordStatic(Keyword.INFECT, GroupFilter.AllCreaturesOpponentsControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Min Yum"
        flavorText = "Once a pariah, now Mirrodin's greatest hope."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e83851a1-e4e8-49ec-af5c-4efe86fa51ad.jpg?1783941300"
        ruling("2011-06-01", "Melira doesn't remove any poison counters you already have or any -1/-1 counters already on creatures you control.")
        ruling("2011-06-01", "If a creature with infect enters under an opponent's control after Melira enters, that creature loses infect.")
        ruling("2011-06-01", "It's possible for a creature an opponent controls to gain infect after Melira enters. For example, your opponent could cast Glistening Oil on a creature, and then Melira's ability and Glistening Oil's ability would be applied in timestamp order, with the most recent effect winning. The damage dealt to you by such a creature won't result in you losing life (because the creature has infect) or in you getting poison counters (because Melira stops them). Similarly, damage dealt to a creature you control by such a creature won't result in damage being marked on the creature or in -1/-1 counters. However, abilities that check whether damage was dealt (such as lifelink or Whispering Specter's triggered ability) will still see that damage.")
    }
}
