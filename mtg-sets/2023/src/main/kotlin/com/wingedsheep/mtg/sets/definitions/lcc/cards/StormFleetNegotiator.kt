package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormFleetNegotiator = card("Storm Fleet Negotiator") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Siren Pirate"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Parley — Whenever this creature attacks, each player reveals the top card of their library. For " +
        "each nonland card revealed this way, you create a Map token. Then each player draws a card. (A " +
        "Map token is an artifact with \"{1}, {T}, Sacrifice this token: Target creature you control " +
        "explores. Activate only as a sorcery.\")"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val (revealed) = forEachPlayerCollecting(Player.Each) {
                listOf(gather(CardSource.TopOfLibrary(1, Player.You), lookAudience = LookAudience.None))
            }
            reveal(revealed)
            run(Effects.CreateMapToken(filter(revealed, GameObjectFilter.Nonland).count))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2ce69f1b-c4a5-4e44-9dfc-4fb65c22e3c6.jpg?1783913922"
        ruling("2023-11-10", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature explores\" trigger as appropriate.")
        ruling("2023-11-10", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
        ruling("2023-11-10", "Except in some very unusual cases, the card each player reveals is the one they'll draw.")
        ruling("2023-11-10", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2023-11-10", "Map tokens are a kind of predefined token. Each one is a colorless artifact with the artifact subtype Map and the ability \"{1}, {T}, Sacrifice this artifact: Target creature you control explores. Activate only as a sorcery.\"")
        ruling("2023-11-10", "In some unusual cases, noncreature permanents may explore. For example, if the creature card returned by Defossilize is somehow not a creature once it's on the battlefield, it can still explore. You'll take all the same actions, and you may end up putting a +1/+1 counter on the permanent. (Note that some effects target a creature, and those effects would still require a legal target to have it explore.)")
        ruling("2023-11-10", "If an ability instructs a creature to explore, its controller reveals the top card of their library. If it's a land card, they'll put it into their hand. Otherwise, they'll put a +1/+1 counter on that creature, then choose to either leave that card on top of their library or put it into their graveyard.")
        ruling("2023-11-10", "Some spells or abilities might cause a creature to explore multiple times in a row. If you reveal a nonland card when a creature explores and leave it on top of your library, then the creature explores again immediately afterwards, you'll reveal the same card again.")
    }
}
