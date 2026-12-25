package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LieutenantHikaruSulu = card("Lieutenant Hikaru Sulu") {
    manaCost = "{2}{G}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Pilot"
    power = 3
    toughness = 3
    oracleText = "Whenever Lieutenant Sulu becomes tapped, he explores. (Reveal the top card of your library. Put " +
        "that card into your hand if it's a land. Otherwise, put a +1/+1 counter on this creature, then " +
        "put the card back or put it into your graveyard.)\n" +
        "{2}{U}: Target creature can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.Explore(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Charles Chaisson"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c404561-b2e4-4f27-b1a9-486c05ed5870.jpg?1793282341"
        ruling("2026-10-07", "If an ability instructs a creature to explore, its controller reveals the top card of their library. If it's a land card, they'll put it into their hand. Otherwise, they'll put a +1/+1 counter on that creature, then choose to either leave that card on top of their library or put it into their graveyard.")
        ruling("2026-10-07", "In some unusual cases, noncreature permanents may explore. For example, if Lieutenant Sulu stops being a creature and then becomes tapped, he can still explore. You'll take all the same actions, and you may end up putting a +1/+1 counter on Lieutenant Sulu.")
        ruling("2026-10-07", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2026-10-07", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature explores\" trigger as appropriate.")
        ruling("2026-10-07", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
    }
}
