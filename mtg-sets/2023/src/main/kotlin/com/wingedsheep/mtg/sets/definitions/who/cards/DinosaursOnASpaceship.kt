package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DinosaursOnASpaceship = card("Dinosaurs on a Spaceship") {
    manaCost = "{4}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Dinosaur"
    power = 7
    toughness = 7
    oracleText = "Vigilance, trample\n" +
        "Other Dinosaurs you control get +1/+1 and have vigilance and trample.\n" +
        "Suspend 4—{3}{R}{W}\n" +
        "Whenever a time counter is removed from this card while it's exiled, create a 2/2 red and white " +
        "Dinosaur creature token with flying and haste."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur"), excludeSelf = true))
    }

    keywordAbility(KeywordAbility.suspend("{3}{R}{W}", 4))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Dinosaur"),
            colors = setOf(Color.RED, Color.WHITE),
            keywords = setOf(Keyword.FLYING, Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/3/4/3406b2d4-d227-4b03-801f-38230161c708.jpg?1783914700"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Narendra Bintara Adi"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/816242c4-54ec-4f49-8f77-b3dbf1576247.jpg?1783914637"
        ruling("2023-10-13", "If this card is suspended, then when the last time counter is removed from it, both its last ability and the \"cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "If you cast a card \"without paying its mana cost,\" such as with suspend, you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those if you want to cast the card.")
        ruling("2024-02-02", "Exiling a card with suspend isn't casting that card. This action doesn't use the stack and can't be responded to.")
        ruling("2024-02-02", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-02-02", "If the second triggered ability is countered, the card can't be cast. It remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "Cards exiled with suspend are exiled face up.")
        ruling("2024-02-02", "Suspend is a keyword that represents three abilities. The first is a static ability that allows you to exile the card from your hand with the specified number of time counters (the number before the dash) on it by paying its suspend cost (listed after the dash). The second is a triggered ability that removes a time counter from the suspended card at the beginning of each of your upkeeps. The third is a triggered ability that gives you the option to cast the card when the last time counter is removed.")
        ruling("2024-02-02", "The mana value of a spell cast without paying its mana cost is determined by its mana cost, even though that cost wasn't paid.")
        ruling("2024-02-02", "Due to a recent rules change to suspend, you are no longer required to cast the suspended card as the second triggered ability of suspend resolves. Instead, as the second triggered ability resolves, you may cast the card. Timing permissions based on the card's type are ignored. If you don't cast the card, it remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
        ruling("2024-02-02", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-02-02", "If the first triggered ability of suspend (the one that removes time counters) is countered, no time counter is removed. The ability will trigger again at the beginning of the card's owner's next upkeep.")
        ruling("2024-02-02", "You can exile a card in your hand using suspend any time you could cast that card. Consider its card type, any effects that modify when you could cast it (such as flash) and any other effects that stop you from casting it (such as from Meddling Mage's ability) to determine if and when you can do this. Whether you could actually complete all steps in casting the card is irrelevant. For example, you can exile a card with suspend that has no mana cost or that requires a target even if no legal targets are available at that time.")
    }
}
