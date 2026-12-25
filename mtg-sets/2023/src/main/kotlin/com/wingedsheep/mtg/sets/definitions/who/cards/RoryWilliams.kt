package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoryWilliams = card("Rory Williams") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Partner with Amy Pond\n" +
        "First strike, lifelink\n" +
        "The Last Centurion — When you cast this spell from anywhere other than exile, exile it with three " +
        "time counters on it. It gains suspend. Then investigate. (Create a Clue token. It's an artifact " +
        "with \"{2}, Sacrifice this token: Draw a card.\")"

    keywordAbility(KeywordAbility.partnerWith("Amy Pond"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(player.asPlayer, Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Amy Pond"), count = 1,
            destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        )))
    }

    keywords(Keyword.FIRST_STRIKE, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        triggerRestriction = Conditions.Not(Conditions.WasCastFromZone(Zone.EXILE))
        effect = Effects.ExileTriggeringSpell() then Effects.Suspend(EffectTarget.TriggeringEntity, 3) then Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Axel Sauerwald"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f51a010d-641c-413f-8f91-0c8ff3b2085c.jpg?1783914624"
        ruling("2023-10-13", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander.")
        ruling("2023-10-13", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2023-10-13", "For example, if you cast Rory Williams from your hand, the triggered ability will exile it and it will gain suspend. When you cast it from exile, it resolves normally.")
        ruling("2023-10-13", "Rory will resolve normally if cast from exile for any reason, not only if it was cast with its suspend ability.")
        ruling("2023-10-13", "If you somehow counter the ability that triggers when you cast Rory Williams, it will resolve normally and will not be exiled.")
        ruling("2023-10-13", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle.\"")
        ruling("2024-02-02", "The mana value of a spell cast without paying its mana cost is determined by its mana cost, even though that cost wasn't paid.")
        ruling("2024-02-02", "If you cast a card \"without paying its mana cost,\" such as with suspend, you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those if you want to cast the card.")
        ruling("2024-02-02", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-02-02", "Due to a recent rules change to suspend, you are no longer required to cast the suspended card as the second triggered ability of suspend resolves. Instead, as the second triggered ability resolves, you may cast the card. Timing permissions based on the card's type are ignored. If you don't cast the card, it remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "You can exile a card in your hand using suspend any time you could cast that card. Consider its card type, any effects that modify when you could cast it (such as flash) and any other effects that stop you from casting it (such as from Meddling Mage's ability) to determine if and when you can do this. Whether you could actually complete all steps in casting the card is irrelevant. For example, you can exile a card with suspend that has no mana cost or that requires a target even if no legal targets are available at that time.")
        ruling("2024-02-02", "Cards exiled with suspend are exiled face up.")
        ruling("2024-02-02", "If the first triggered ability of suspend (the one that removes time counters) is countered, no time counter is removed. The ability will trigger again at the beginning of the card's owner's next upkeep.")
        ruling("2024-02-02", "If the second triggered ability is countered, the card can't be cast. It remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "Exiling a card with suspend isn't casting that card. This action doesn't use the stack and can't be responded to.")
        ruling("2024-02-02", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-02-02", "Suspend is a keyword that represents three abilities. The first is a static ability that allows you to exile the card from your hand with the specified number of time counters (the number before the dash) on it by paying its suspend cost (listed after the dash). The second is a triggered ability that removes a time counter from the suspended card at the beginning of each of your upkeeps. The third is a triggered ability that gives you the option to cast the card when the last time counter is removed.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
    }
}
