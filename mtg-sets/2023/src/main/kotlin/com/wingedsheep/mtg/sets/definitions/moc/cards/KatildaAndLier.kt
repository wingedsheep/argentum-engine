package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KatildaAndLier = card("Katilda and Lier") {
    manaCost = "{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a Human spell, target instant or sorcery card in your graveyard gains flashback " +
        "until end of turn. The flashback cost is equal to its mana cost. (You may cast that card from " +
        "your graveyard for its flashback cost. Then exile it.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Human"))
        val t = target(TargetFilter.InstantOrSorceryInGraveyard.ownedByYou())
        effect = Effects.GrantFlashback(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "446"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a30ee96-00a0-4da9-a2e3-f87dedf2698f.jpg?1783917078"
        ruling("2023-04-14", "If you cast a spell with flashback, you can’t pay any alternative costs such as overload costs. You can pay additional costs such as kicker costs. If the spell has any mandatory additional costs, you must pay those to cast the spell with flashback.")
        ruling("2023-04-14", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2023-04-14", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you’re paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2023-04-14", "You must still follow any timing restrictions and permissions, including those based on the card’s type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-04-14", "If a card with no mana cost gains flashback, it has no flashback cost. It can’t be cast this way.")
        ruling("2023-04-14", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-04-14", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2023-04-14", "If you cast an instant or sorcery with {X} in its mana cost this way, you still choose the value of X as part of casting the spell and pay that cost.")
        ruling("2023-04-14", "If a card with flashback is put into your graveyard during your turn, you can cast it if it’s legal to do so before any other player can take any actions.")
        ruling("2023-04-14", "If a card has multiple instances of flashback, you may choose any of its flashback costs to pay.")
    }
}
