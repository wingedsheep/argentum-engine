package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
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

val FrodoAdventurousHobbit = card("Frodo, Adventurous Hobbit") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Halfling Scout"
    power = 1
    toughness = 3
    oracleText = "Partner with Sam, Loyal Attendant\n" +
        "Vigilance\n" +
        "Whenever Frodo attacks, if you gained 3 or more life this turn, the Ring tempts you. Then if " +
        "Frodo is your Ring-bearer and the Ring has tempted you two or more times this game, draw a card."

    keywordAbility(KeywordAbility.partnerWith("Sam, Loyal Attendant"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            t.asPlayer, Effects.May(Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.named("Sam, Loyal Attendant"),
                destination = SearchDestination.HAND,
                reveal = true
            ))
        )
    }

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouGainedLifeThisTurnAtLeast(3)
        effect = Effects.TheRingTemptsYou() then
            Effects.If(Conditions.All(Conditions.SourceIsRingBearer, Conditions.RingHasTemptedYouAtLeast(2)), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Axel Sauerwald"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/328df403-7428-4b17-bdd1-9759fc0f32d8.jpg?1783916041"
        ruling("2023-06-16", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-06-16", "Each time the Ring tempts you, you must choose a creature if you control one.")
        ruling("2023-06-16", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player, whether or not they have that card in their library.")
        ruling("2023-06-16", "The Ring tempts you just once, no matter how much life you've gained past 3 life.")
        ruling("2023-06-16", "If the creature you choose as your Ring-bearer was already your Ring-bearer, that still counts as choosing that creature as your Ring-bearer for the purpose of abilities that trigger \"whenever you choose a creature as your Ring-bearer\" or abilities that care about which creature was chosen as your Ring-bearer.")
        ruling("2023-06-16", "As the Ring tempts you, you get an emblem named The Ring if you don't have one. Then your emblem gains its next ability and you choose a creature you control to become (or remain) your Ring-bearer.")
        ruling("2023-06-16", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2023-06-16", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2023-06-16", "The Ring can tempt you even if you don't control a creature. In this case, abilities that trigger \"whenever the Ring tempts you\" will still trigger.")
        ruling("2023-06-16", "The Ring gains its abilities in order from top to bottom. Once it gains an ability, it has that ability for the rest of the game.")
        ruling("2023-06-16", "If you haven't gained 3 or more life by the time Frodo, Adventurous Hobbit attacks, the ability won't trigger at all.")
        ruling("2023-06-16", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2023-06-16", "Frodo, Adventurous Hobbit's ability looks at how much life you've gained in the turn, even if it wasn't on the battlefield when you gained life. It doesn't care if you also lost life, even if you lost more life than you gained.")
        ruling("2023-06-16", "Some spells and abilities that cause the Ring to tempt you may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Ring won't tempt you.")
        ruling("2023-06-16", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2023-06-16", "To have two commanders, both must have the partner ability or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
        ruling("2023-06-16", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
        ruling("2023-06-16", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Frodo, Adventurous Hobbit and Sam, Loyal Attendant are your commanders, your deck may contain cards with white, black, and/or green in their color identity, but not blue or red.")
        ruling("2023-06-16", "Each player can have only one emblem named The Ring and only one Ring-bearer at a time.")
    }
}
