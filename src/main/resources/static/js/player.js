/* Playback Engine: play / pause / next / prev / reset + kecepatan animasi. */
(function () {
    var BASE_DELAY = 850;

    function Player(options) {
        this.onChange = options.onChange || function () {};
        this.snapshots = [];
        this.index = 0;
        this.playing = false;
        this.speed = 1;
        this.timer = null;
    }

    Player.prototype.load = function (snapshots) {
        this.stopTimer();
        this.playing = false;
        this.snapshots = Array.isArray(snapshots) ? snapshots : [];
        this.index = 0;
        this.emit();
    };

    Player.prototype.current = function () {
        return this.snapshots.length ? this.snapshots[this.index] : null;
    };

    Player.prototype.delay = function () {
        return BASE_DELAY / this.speed;
    };

    Player.prototype.setSpeed = function (speed) {
        this.speed = Math.min(2, Math.max(0.5, Number(speed) || 1));
        if (this.playing) {
            this.stopTimer();
            this.schedule();
        }
    };

    Player.prototype.play = function () {
        if (!this.snapshots.length) {
            return;
        }
        if (this.index >= this.snapshots.length - 1) {
            this.index = 0;
        }
        this.playing = true;
        this.emit();
        this.schedule();
    };

    Player.prototype.pause = function () {
        this.playing = false;
        this.stopTimer();
        this.emit();
    };

    Player.prototype.toggle = function () {
        if (this.playing) {
            this.pause();
        } else {
            this.play();
        }
    };

    Player.prototype.next = function () {
        if (this.playing) {
            this.pause();
        }
        if (this.index < this.snapshots.length - 1) {
            this.index += 1;
            this.emit();
        }
    };

    Player.prototype.prev = function () {
        if (this.playing) {
            this.pause();
        }
        if (this.index > 0) {
            this.index -= 1;
            this.emit();
        }
    };

    Player.prototype.reset = function () {
        this.stopTimer();
        this.playing = false;
        this.index = 0;
        this.emit();
    };

    Player.prototype.schedule = function () {
        var self = this;
        this.timer = window.setTimeout(function () {
            if (!self.playing) {
                return;
            }
            if (self.index < self.snapshots.length - 1) {
                self.index += 1;
                self.emit();
                self.schedule();
            } else {
                self.playing = false;
                self.stopTimer();
                self.emit();
            }
        }, this.delay());
    };

    Player.prototype.stopTimer = function () {
        if (this.timer) {
            window.clearTimeout(this.timer);
            this.timer = null;
        }
    };

    Player.prototype.emit = function () {
        this.onChange();
    };

    window.Player = Player;
})();
