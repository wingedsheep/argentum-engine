package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dichotomancy
 * {7}{U}{U}
 * Sorcery
 * For each tapped nonland permanent target opponent controls, search that player's library for a
 * card with the same name as that permanent. Put those cards onto the battlefield under your
 * control, then that player shuffles.
 * Suspend 3—{1}{U}{U}
 *
 * One search per permanent, so two permanents sharing a name find two different cards. Each search is
 * of a hidden zone for a card with a stated quality, so it may fail to find. Only permanent cards are
 * offered: anything else sharing a name couldn't be put onto the battlefield. No "searched their
 * library" event is emitted, because you search an opponent's library, not your own.
 */
val Dichotomancy = card("Dichotomancy") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "For each tapped nonland permanent target opponent controls, search that player's library for a card with the same name as that permanent. Put those cards onto the battlefield under your control, then that player shuffles.\n" +
        "Suspend 3—{1}{U}{U} (Rather than cast this card from your hand, you may pay {1}{U}{U} and exile it with three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost.)"

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val found = forEachInGroupAccumulating(
                GroupFilter(GameObjectFilter.NonlandPermanent.tapped().targetOpponentControls())
            ) { soFar ->
                val sameName = gather(
                    CardSource.FromZone(
                        Zone.LIBRARY,
                        opponent.asPlayer,
                        GameObjectFilter.Permanent.sharingNameWith(EffectTarget.IterationEntity)
                    ),
                    search = true
                )
                chooseUpTo(
                    1,
                    from = exclude(sameName, soFar),
                    prompt = "Search that player's library for a card with the same name as this permanent"
                )
            }
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(opponent))
        }
    }

    keywordAbility(KeywordAbility.suspend("{1}{U}{U}", 3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61583ead-bccc-44d9-bd1d-2a13511990b5.jpg?1783943162"
        ruling("2024-02-02", "The mana value of a spell cast without paying its mana cost is determined by its mana cost, even though that cost wasn't paid.")
        ruling("2024-02-02", "Suspend is a keyword that represents three abilities. The first is a static ability that allows you to exile the card from your hand with the specified number of time counters (the number before the dash) on it by paying its suspend cost (listed after the dash). The second is a triggered ability that removes a time counter from the suspended card at the beginning of each of your upkeeps. The third is a triggered ability that gives you the option to cast the card when the last time counter is removed.")
        ruling("2024-02-02", "You can exile a card in your hand using suspend any time you could cast that card. Consider its card type, any effects that modify when you could cast it (such as flash) and any other effects that stop you from casting it (such as from Meddling Mage's ability) to determine if and when you can do this. Whether you could actually complete all steps in casting the card is irrelevant. For example, you can exile a card with suspend that has no mana cost or that requires a target even if no legal targets are available at that time.")
        ruling("2024-02-02", "Cards exiled with suspend are exiled face up.")
        ruling("2024-02-02", "Exiling a card with suspend isn't casting that card. This action doesn't use the stack and can't be responded to.")
        ruling("2024-02-02", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "If the first triggered ability of suspend (the one that removes time counters) is countered, no time counter is removed. The ability will trigger again at the beginning of the card's owner's next upkeep.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
        ruling("2024-02-02", "If the second triggered ability is countered, the card can't be cast. It remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "Due to a recent rules change to suspend, you are no longer required to cast the suspended card as the second triggered ability of suspend resolves. Instead, as the second triggered ability resolves, you may cast the card. Timing permissions based on the card's type are ignored. If you don't cast the card, it remains exiled with no time counters on it, and it's no longer suspended.")
        ruling("2024-02-02", "If you cast a card \"without paying its mana cost,\" such as with suspend, you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those if you want to cast the card.")
        ruling("2024-02-02", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2007-02-01", "The cards all enter simultaneously. If one of the cards that's entering is an Aura, it must enter attached to a permanent already on the battlefield. It can't enter attached to another permanent entering via Dichotomancy. If an Aura can't enter this way, it remains in the opponent's library.")
    }
}
