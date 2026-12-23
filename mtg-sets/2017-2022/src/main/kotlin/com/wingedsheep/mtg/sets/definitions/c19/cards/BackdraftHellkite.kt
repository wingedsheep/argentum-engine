package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BackdraftHellkite = card("Backdraft Hellkite") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature attacks, each instant and sorcery card in your graveyard gains flashback " +
        "until end of turn. The flashback cost is equal to its mana cost."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.InstantOrSorcery))
            run(Effects.ForEachInCollection(cards, Effects.GrantFlashback(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Rudy Siswanto"
        flavorText = "Memories burn with the brightest flames."
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2af9027d-c1d2-49b6-b303-04e37d38e010.jpg?1783932807"
        ruling("2019-08-23", "Once Backdraft Hellkite has attacked, its ability will resolve and grant the appropriate cards flashback even if Backdraft Hellkite leaves the battlefield before the ability resolves or after it resolves but before you cast the spells.")
        ruling("2019-08-23", "Only instant and sorcery cards in your graveyard when Backdraft Hellkite's triggered ability resolves will gain flashback. Instant and sorcery cards that are put into your graveyard later in the turn won't gain flashback.")
        ruling("2021-03-19", "If a card with no mana cost gains flashback, it has no flashback cost. It can't be cast this way.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2021-03-19", "If you cast a spell with flashback, you can't pay any alternative costs such as overload costs. You can pay additional costs such as kicker costs. If the spell has any mandatory additional costs, you must pay those to cast the spell with flashback.")
        ruling("2021-03-19", "If a card has multiple instances of flashback, you may choose any of its flashback costs to pay.")
        ruling("2021-03-19", "If a split card gains flashback, you pay only the cost of the half you're casting.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "If you cast an instant or sorcery with {X} in its mana cost this way, you still choose the value of X as part of casting the spell and pay that cost.")
    }
}
