/**
 * 语镜 Spark Studio - TTS 朗读工具
 * 基于浏览器 Web Speech API, 无需服务端 TTS 引擎
 * 用法:
 *   const tts = new SpeechPlayer();
 *   tts.speak("Hello world", { rate: 0.95, lang: 'en-US' });
 *   tts.stop();
 */
(function (root) {
    'use strict';

    function pickEnglishVoice() {
        if (!('speechSynthesis' in window)) return null;
        const voices = window.speechSynthesis.getVoices();
        if (!voices.length) return null;
        // 优先级: en-US / en-GB / 任意 en-*
        return voices.find(v => v.lang === 'en-US')
            || voices.find(v => v.lang === 'en-GB')
            || voices.find(v => /^en/i.test(v.lang))
            || voices[0];
    }

    class SpeechPlayer {
        constructor() {
            this.current = null;
            this.synth = (typeof window !== 'undefined' && window.speechSynthesis) ? window.speechSynthesis : null;
            // 触发 voices 加载
            if (this.synth && typeof this.synth.onvoiceschanged !== 'undefined') {
                this.synth.onvoiceschanged = () => {};
            }
        }

        isAvailable() { return !!this.synth; }

        stop() {
            if (!this.synth) return;
            this.synth.cancel();
            this.current = null;
        }

        speak(text, opts) {
            if (!this.synth || !text) return;
            opts = opts || {};
            this.stop();

            // 长文本切成短句, 避免一次性合成失败
            const chunks = this._split(text, 180);
            let i = 0;
            const speakChunk = () => {
                if (i >= chunks.length) {
                    if (opts.onend) opts.onend();
                    return;
                }
                const u = new SpeechSynthesisUtterance(chunks[i]);
                u.lang = opts.lang || 'en-US';
                u.rate = (typeof opts.rate === 'number') ? opts.rate : 0.95;
                u.pitch = (typeof opts.pitch === 'number') ? opts.pitch : 1.0;
                const voice = pickEnglishVoice();
                if (voice) u.voice = voice;
                u.onend = () => {
                    i++;
                    if (opts.onprogress) opts.onprogress(i / chunks.length);
                    speakChunk();
                };
                u.onerror = () => { if (opts.onerror) opts.onerror(); };
                this.current = u;
                this.synth.speak(u);
            };
            speakChunk();
        }

        _split(text, max) {
            // 先按句号/问号/感叹号/换行分句, 再按长度
            const sentences = text.split(/(?<=[.!?\n])\s+/);
            const out = [];
            let buf = '';
            for (const s of sentences) {
                if ((buf + ' ' + s).trim().length > max && buf) {
                    out.push(buf.trim());
                    buf = s;
                } else {
                    buf = (buf ? buf + ' ' : '') + s;
                }
            }
            if (buf.trim()) out.push(buf.trim());
            return out;
        }
    }

    root.SpeechPlayer = SpeechPlayer;
})(window);