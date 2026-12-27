package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val InevitableBetrayal = card("Inevitable Betrayal") {
    manaCost = ""
    colorIdentity = "U"
    colorIndicator = "U"
    typeLine = "Sorcery"
    oracleText = "Suspend 3—{1}{U}{U} (Rather than cast this card from your hand, pay {1}{U}{U} and exile it with three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost.)\n" +
        "Search target opponent's library for a creature card and put that card onto the battlefield under your control. Then that player shuffles."

    keywordAbility(KeywordAbility.suspend("{1}{U}{U}", 3))

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.LIBRARY, Player.TargetOpponent, GameObjectFilter.Creature), search = true)
            val chosen = chooseUpTo(1, creatures, prompt = "Search for a creature card")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(t))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71725895-38cd-4017-bbf0-0b7dc9b5db60.jpg?1783926877"
        ruling("2021-06-18", "You may fail to find a creature card in your opponent's library. This may be because they don't have any creature cards, or it may be because you simply don't like any of the creature cards they do have.")
        ruling("2024-02-02", "Due to a recent rules change to suspend, you are no longer required to cast the suspended card as the second triggered ability of suspend resolves. Instead, as the second triggered ability resolves, you may cast the card. Timing permissions based on the card's type are ignored. If you don't cast the card, it remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "If the second triggered ability is countered, the card can't be cast. It remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "If the first triggered ability of suspend (the one that removes time counters) is countered, no time counter is removed. The ability will trigger again at the beginning of the card's owner's next upkeep.")
        ruling("2024-02-02", "Exiling a card with suspend isn't casting that card. This action doesn't use the stack and can't be responded to.")
        ruling("2024-02-02", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-02-02", "If you cast a card \"without paying its mana cost,\" such as with suspend, you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those if you want to cast the card.")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-02-02", "You can exile a card in your hand using suspend any time you could cast that card. Consider its card type, any effects that modify when you could cast it (such as flash) and any other effects that stop you from casting it (such as from Meddling Mage's ability) to determine if and when you can do this. Whether you could actually complete all steps in casting the card is irrelevant. For example, you can exile a card with suspend that has no mana cost or that requires a target even if no legal targets are available at that time.")
        ruling("2024-02-02", "A card with no mana cost can't be cast normally; you'll need a way to cast it for an alternative cost or without paying its mana cost, such as by suspending it.")
        ruling("2024-02-02", "If a card with no mana cost is given an alternative cost equal to its mana cost (by Snapcaster Mage, for example), that cost cannot be paid and the card cannot be cast this way.")
        ruling("2024-02-02", "Cards exiled with suspend are exiled face up.")
        ruling("2024-02-02", "The mana value of a spell cast without paying its mana cost is determined by its mana cost, even though that cost wasn't paid.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
        ruling("2024-02-02", "Suspend is a keyword that represents three abilities. The first is a static ability that allows you to exile the card from your hand with the specified number of time counters (the number before the dash) on it by paying its suspend cost (listed after the dash). The second is a triggered ability that removes a time counter from the suspended card at the beginning of each of your upkeeps. The third is a triggered ability that gives you the option to cast the card when the last time counter is removed.")
    }
}
