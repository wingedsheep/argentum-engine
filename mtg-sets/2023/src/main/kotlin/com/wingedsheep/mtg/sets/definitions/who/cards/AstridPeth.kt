package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AstridPeth = card("Astrid Peth") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Whenever Astrid Peth enters or attacks, create a Food token.\n" +
        "Brand-new Sky — Whenever you sacrifice a Clue or Food, Astrid Peth explores. (Reveal the top card " +
        "of your library. Put that card into your hand if it's a land. Otherwise, put a +1/+1 counter on " +
        "this creature, then put the card back or put it into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreateFood()
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Any.withAnySubtype("Clue", "Food"))
        effect = Effects.Explore(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cda3aa2-5fac-4188-bdad-dc369a089d00.jpg?1783914683"
        ruling("2023-10-13", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
        ruling("2023-10-13", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2023-10-13", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature you control explores\" trigger if appropriate.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Maraleaf Rider's ability (an ability with \"Sacrifice a Food\" in its cost).")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
    }
}
