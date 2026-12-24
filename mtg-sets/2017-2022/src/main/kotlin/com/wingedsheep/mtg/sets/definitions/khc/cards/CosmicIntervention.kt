package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CosmicIntervention = card("Cosmic Intervention") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If a permanent you control would be put into a graveyard from the battlefield this turn, exile it " +
        "instead. Return it to the battlefield under its owner's control at the beginning of the next end " +
        "step.\n" +
        "Foretell {1}{W} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    keywordAbility(KeywordAbility.foretell("{1}{W}"))

    spell {
        effect = Effects.GrantReplacementEffect(
            replacement = RedirectZoneChangeWith(
                newDestination = Zone.EXILE,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Permanent.youControl(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD,
                ),
                additionalEffect = Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.EXILE),
                ),
            ),
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/933c4a54-5c3a-496b-aa35-edf791155d8d.jpg?1783928340"
        ruling("2021-02-05", "Once Cosmic Intervention resolves, any “When [this creature] dies” abilities of permanents you control won’t trigger for the rest of the turn because those permanents won’t be put into the graveyard.")
        ruling("2021-02-05", "If a token permanent would be put into a graveyard, it’s exiled and then ceases to exist. It won’t return to the battlefield.")
        ruling("2021-02-05", "If you return an Aura this way, you choose what the Aura will enchant just before it enters the battlefield. An Aura returning to the battlefield this way doesn’t target the player or permanent it will enchant, so permanents or players with hexproof may be chosen; however, the chosen recipient must be able to legally be enchanted by the Aura, so a player or permanent with protection from one of the Aura’s qualities can’t be chosen this way. If there’s nothing legal for the Aura to enchant, it stays in exile.")
        ruling("2021-02-05", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player’s turn. In most cases, if you foretell a card that isn’t an instant (or doesn’t have flash), you’ll have to wait until your next turn to cast it.")
        ruling("2021-02-05", "Each permanent that is exiled instead of being put into a graveyard from the battlefield creates its own triggered ability to return itself. Those abilities all trigger at the beginning of the next end step, and you can choose the order in which those abilities will go on the stack. The cards will be returned to the battlefield one at a time as those abilities resolve.")
        ruling("2021-02-05", "If you’re casting a foretold card from exile for its foretell cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2021-02-05", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you’re taking the action, no other player can respond by trying to remove the card from your hand.")
    }
}
